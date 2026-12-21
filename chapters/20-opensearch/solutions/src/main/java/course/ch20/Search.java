package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;
import java.sql.Connection;

public class Search {
    private final SearchHttp http;
    private final String index;

    public Search(SearchHttp http, String index) {
        this.http = http;
        this.index = index;
    }

    // ШАГ 1 · Явный mapping ───────────────────────────
    /**
     * Создай индекс с полями code и category для точных совпадений, name для полнотекстового поиска и stock для целых чисел.
     * Пример — code, category ⇒ keyword / name ⇒ text / stock ⇒ integer.
     * Подсказка — Схема нужна до первой записи.
     */
    public void create() {
        var fields = Map.of("code", Map.of("type","keyword"), "category", Map.of("type","keyword"),
                "name", Map.of("type","text"), "stock", Map.of("type","integer"));
        http.call("PUT", index, Map.of("mappings", Map.of("properties", fields)));
    }

    // ШАГ 2 · Пакетная запись ───────────────────────────
    /**
     * Передай товары одной пакетной командой. Повтор кода обновляет документ. На пустом списке ничего не делай. При частичной ошибке выброси IllegalStateException.
     * Пример — A,B,A ⇒ 2 документа / stock=oops ⇒ ошибка.
     * Подсказка — Проверь ошибки отдельных элементов даже при HTTP 200.
     */
    public void bulk(List<Map<String,Object>> docs) throws Exception {
        if (docs.isEmpty()) return;
        StringBuilder body = new StringBuilder();
        for (var doc : docs) {
            body.append(http.json.writeValueAsString(Map.of("index", Map.of("_id", doc.get("code"))))).append('\n');
            body.append(http.json.writeValueAsString(doc)).append('\n');
        }
        var result = http.call("POST", index + "/_bulk?refresh=true", body.toString());
        if (result.path("errors").asBoolean()) throw new IllegalStateException(result.toString());
    }

    // ШАГ 3 · Поиск и страницы ───────────────────────────
    /**
     * Верни коды со словом в названии и точной категорией. Сортируй по убыванию остатка, при равенстве по возрастанию кода. offset задаёт число пропускаемых строк.
     * Пример — TEA, hot, 0, 1 ⇒ B / tea, hot, 1, 2 ⇒ A.
     * Подсказка — Фильтр категории не должен менять регистр.
     */
    public List<String> find(String word, String category, int offset, int size) {
        var bool = Map.of("must", Map.of("match", Map.of("name",word)),
                "filter", Map.of("term", Map.of("category",category)));
        var body = Map.of("query", Map.of("bool", bool), "from",offset, "size",size,
                "sort",List.of(Map.of("stock","desc"),Map.of("code","asc")));
        List<String> codes = new ArrayList<>();
        for (var hit : http.call("POST", index + "/_search", body).at("/hits/hits")) {
            codes.add(hit.get("_id").asText());
        }
        return codes;
    }

    // ШАГ 4 · Агрегации ───────────────────────────
    /**
     * Получить число товаров по каждой категории средствами OpenSearch. В справочнике до 100 категорий.
     * Пример — hot,hot,cold ⇒ hot=2, cold=1 / пустой индекс ⇒ пустая карта.
     * Подсказка — Число документов и число групп задаются отдельно.
     */
    public Map<String,Long> totals() {
        var terms = Map.of("field","category","size",100);
        var body = Map.of("size",0,"aggs",Map.of("groups",Map.of("terms",terms)));
        Map<String,Long> counts = new HashMap<>();
        for (var b : http.call("POST",index + "/_search",body).at("/aggregations/groups/buckets")) {
            counts.put(b.get("key").asText(), b.get("doc_count").asLong());
        }
        return counts;
    }

    // ШАГ 5 · Восстановление из PostgreSQL ───────────────────────────
    /**
     * Заново создай проекцию небольшой таблицы product(code,name,category,stock) в новом пустом индексе. Сохрани прежний индекс и оставь переданное соединение открытым.
     * Пример — устаревший поиск Tea ⇒ A / после восстановления Tea ⇒ B.
     * Подсказка — Сравни имя товара в БД с документом того же кода.
     */
    public void rebuild(Connection db) throws Exception {
        create();
        try (var st = db.prepareStatement("select code,name,category,stock from product");
             var rs = st.executeQuery()) {
            List<Map<String,Object>> docs = new ArrayList<>();
            while (rs.next()) {
                docs.add(Map.of("code",rs.getString(1),"name",rs.getString(2),
                        "category",rs.getString(3),"stock",rs.getInt(4)));
            }
            bulk(docs);
        }
    }
}
