package course.mdm;

import com.hazelcast.map.IMap;
import course.xml.Catalog;
import java.io.ByteArrayInputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.jms.Session;
import javax.jms.MessageProducer;
import javax.jms.MessageConsumer;
import javax.jms.TextMessage;
import javax.xml.XMLConstants;
import javax.xml.bind.*;
import javax.xml.stream.*;
import javax.xml.validation.SchemaFactory;
import org.springframework.batch.core.*;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.transaction.support.TransactionTemplate;

public class Platform {
    private final BatchRuntime rt;
    private final SearchHttp http;
    private final LocalBus bus;
    private final IMap<String,String> cards;

    public Platform(BatchRuntime rt, SearchHttp http, LocalBus bus) {
        this.rt = rt;
        this.http = http;
        this.bus = bus;
        this.cards = bus.node.getMap("cards");
    }

    // Один маршрут записи для HTTP и для уже открытой транзакции Spring Batch.
    private Card write(Card item) {
        if (item == null || item.code == null || !item.code.matches("[A-Za-z0-9_-]{1,40}")) {
            throw new Problem("code", "Допустимы 1–40 латинских букв, цифр, _ и -");
        }
        if (item.name == null || item.name.isBlank()) throw new Problem("name", "Заполни название");
        if (item.stock < 0) throw new Problem("stock", "Остаток не может быть отрицательным");
        Card card = new Card(item.code, item.name.strip(), item.stock);
        rt.db.update("insert into product(code,name,stock) values (?,?,?) on conflict(code) "
                + "do update set name=excluded.name,stock=excluded.stock", card.code,card.name,card.stock);
        rt.db.update("insert into outbox(code) values (?)",card.code);
        return card;
    }

    // ШАГ 1 ──────────────────────────────────────────────
    /**
     * Сохрани товар и событие атомарно.
     * Пример. A, Чай, 2 → карточка A.
     * Подсказка. Объедини проверку и запись для двух входов.
     */
    public Card save(Card input) {
        return new TransactionTemplate(rt.tx).execute(s -> write(input));
    }

    // ШАГ 2 ──────────────────────────────────────────────
    /**
     * Проверь XML по схеме и верни карточки.
     * Пример. отрицательный stock → Problem с field=stock.
     * Подсказка. Проверь документ до запуска Job.
     */
    public List<Card> parse(byte[] xml) {
        List<Problem> problems = new ArrayList<>();
        try {
            var xsd = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            xsd.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            xsd.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var in = JAXBContext.newInstance(Catalog.class).createUnmarshaller();
            in.setSchema(xsd.newSchema(Platform.class.getResource("/catalog.xsd")));
            in.setEventHandler(event -> {
                String text = event.getMessage();
                String field = text.contains("stock") || text.contains("minInclusive")
                        || text.contains("int'") || text.contains("integer") ? "stock" : "xml";
                if (text.contains("'code'")) field = "code";
                if (text.contains("name}") || text.contains(":name")) field = "name";
                int line = event.getLocator() == null ? -1 : event.getLocator().getLineNumber();
                problems.add(new Problem(field, "Строка " + line + " — " + text));
                return false;
            });
            var factory = XMLInputFactory.newFactory();
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            var reader = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
            try {
                Catalog catalog = (Catalog) in.unmarshal(reader);
                List<Card> cards = new ArrayList<>();
                for (Catalog.Product p : catalog.getProduct()) {
                    cards.add(new Card(p.getCode(), p.getName(), p.getStock()));
                }
                return cards;
            } finally {
                reader.close();
            }
        } catch (Exception e) {
            if (!problems.isEmpty()) throw problems.get(0);
            throw new Problem("xml", "Проверь структуру и формат XML");
        }
    }

    // ШАГ 3 ──────────────────────────────────────────────
    /**
     * Запусти импорт целого каталога через Spring Batch.
     * Пример. корректный файл → id и статус.
     * Подсказка. Одна порция должна вмещать весь учебный файл.
     */
    public synchronized Map<String,Object> load(byte[] xml) throws Exception {
        List<Card> items = parse(xml);
        String version = Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256").digest(xml));
        var params = new JobParametersBuilder().addString("version", version).toJobParameters();
        var previous = rt.repository.getLastJobExecution("importCatalog", params);
        if (previous != null && previous.getStatus() == BatchStatus.COMPLETED) {
            return status(previous.getId());
        }
        var step = rt.steps.get("cards").<Card,Card>chunk(items.size())
                .reader(new ListItemReader<>(items))
                .writer(chunk -> { for (Card card : chunk) write(card); }).build();
        var job = rt.jobs.get("importCatalog").start(step).build();
        var execution = rt.launcher.run(job, params);
        if (execution.getStatus() != BatchStatus.COMPLETED) {
            for (Throwable cause : execution.getAllFailureExceptions()) {
                if (cause instanceof Problem) throw (Problem) cause;
            }
            throw new Problem(500, "job", "Ошибка импорта " + execution.getId());
        }
        return status(execution.getId());
    }

    // ШАГ 3 ──────────────────────────────────────────────
    /**
     * Верни сохранённый статус попытки.
     * Пример. несуществующий id → 404.
     * Подсказка. Посмотри таблицы JobRepository.
     */
    public Map<String,Object> status(long id) {
        List<String> states = rt.db.queryForList(
                "select status from batch_job_execution where job_execution_id=?", String.class,id);
        if (states.isEmpty()) throw new Problem(404,"id","Нет такой попытки");
        return Map.of("id",id,"status",states.get(0));
    }

    private Card current(String code) {
        var items = rt.db.query("select code,name,stock from product where code=?",
                (r,n) -> new Card(r.getString(1),r.getString(2),r.getInt(3)),code);
        if (items.isEmpty()) throw new Problem(404,"code","Товар не найден");
        return items.get(0);
    }

    // ШАГ 4 ──────────────────────────────────────────────
    /**
     * Прочитай карточку из кеша или таблицы.
     * Пример. неизвестный код → 404.
     * Подсказка. Ограничь время жизни кеша.
     */
    public Card get(String code) throws Exception {
        String value = cards.get(code);
        if (value != null) return http.json.readValue(value,Card.class);
        Card item = current(code);
        cards.set(code,http.json.writeValueAsString(item),60,TimeUnit.SECONDS);
        return item;
    }

    // ШАГ 5 ──────────────────────────────────────────────
    /**
     * Передай ожидающие события через JMS и обнови обе проекции.
     * Пример. пустой журнал → 0.
     * Подсказка. Отмечай событие после подтверждения обработки.
     */
    public synchronized int sync() throws Exception {
        List<Long> ids = rt.db.queryForList("select id from outbox where not sent order by id",Long.class);
        if (ids.isEmpty()) return 0;
        try (Session out = bus.session(); Session in = bus.session();
             MessageProducer sender = out.createProducer(out.createQueue("changes"));
             MessageConsumer receiver = in.createConsumer(in.createQueue("changes"))) {
            for (Long id : ids) sender.send(out.createTextMessage(id.toString()));
            out.commit();
            int processed = 0;
            while (processed < ids.size()) {
                TextMessage msg = (TextMessage) receiver.receive(5000);
                if (msg == null) throw new IllegalStateException("Нет сообщения");
                long id = Long.parseLong(msg.getText());
                var codes = rt.db.queryForList("select code from outbox where id=? and not sent",String.class,id);
                if (!codes.isEmpty()) {
                    String code = codes.get(0);
                    http.call("PUT","catalog/_doc/" + code + "?refresh=true",current(code));
                    cards.delete(code);
                    in.commit();
                    processed += rt.db.update("update outbox set sent=true where id=? and not sent",id);
                } else {
                    in.commit();
                }
            }
            return processed;
        }
    }

    // ШАГ 6 ──────────────────────────────────────────────
    /**
     * Найди карточки по названию в OpenSearch.
     * Пример. tea → совпадающие товары по коду.
     * Подсказка. Учти поле hits.hits.
     */
    public List<Card> search(String query) throws Exception {
        if (query == null || query.isBlank()) throw new Problem("q","Нужен поисковый запрос");
        var body = Map.of("query",Map.of("match",Map.of("name",query)),
                "sort",List.of(Map.of("code","asc")),"size",100);
        List<Card> result = new ArrayList<>();
        for (var hit : http.call("POST","catalog/_search",body).at("/hits/hits")) {
            result.add(http.json.treeToValue(hit.get("_source"),Card.class));
        }
        return result;
    }
}
