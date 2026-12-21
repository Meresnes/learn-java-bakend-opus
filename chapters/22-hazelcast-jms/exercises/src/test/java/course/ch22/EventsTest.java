package course.ch22;

import javax.jms.*;
import com.hazelcast.map.IMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · Инвалидация кеша через очередь")
class EventsTest {
    private static LocalBus bus;
    private Events events;
    private IMap<String,String> cards;

    @BeforeAll static void start() throws Exception { bus = new LocalBus(); }
    @AfterAll static void stop() throws Exception { bus.close(); }
    @BeforeEach void init() {
        cards = bus.node.getMap("cards");
        cards.clear();
        IMap<String,Boolean> seen = bus.node.getMap("seen");
        seen.clear();
        events = new Events(cards, seen);
    }

    @Test
    @DisplayName("Шаг 1 · Чтение с TTL")
    void step01() throws Exception {
        assertThat(events.get("A", () -> "old", 1)).as("На попадании не вызывай поставщика.").isEqualTo("old");
        assertThat(events.get("A", () -> "wrong", 1)).isEqualTo("old");
        assertThat(cards.getEntryView("A").getExpirationTime()).isPositive();
        Thread.sleep(1500);
        assertThat(events.get("A", () -> "new", 1)).isEqualTo("new");
    }

    @Test
    @DisplayName("Шаг 2 · Отправка события")
    void step02() throws Exception {
        try (var out = bus.session(); var in = bus.session();
             var receiver = in.createConsumer(in.createQueue("products"))) {
            events.send(out,"m1","A");
            var m = (TextMessage) receiver.receive(3000);
            assertThat(m).as("Создание сообщения само по себе не отправляет его.").isNotNull();
            assertThat(m.getText()).isEqualTo("A");
            assertThat(m.getStringProperty("eventId")).isEqualTo("m1");
            in.commit();
        }
    }

    @Test
    @DisplayName("Шаг 3 · Безопасный повтор")
    void step03() throws Exception {
        cards.put("A","old");
        cards.put("B","other");
        assertThat(events.invalidate("m2","A")).as("Идентификатор события и ключ товара имеют разные назначения.").isTrue();
        assertThat(cards.containsKey("A")).isFalse();
        cards.put("A","fresh");
        assertThat(events.invalidate("m2","A")).isFalse();
        assertThat(cards.get("A")).isEqualTo("fresh");
        assertThat(cards.get("B")).isEqualTo("other");
    }

    @Test
    @DisplayName("Шаг 4 · Откат доставки")
    void step04() throws Exception {
        try (var out = bus.session(); var in = bus.session();
             var receiver = in.createConsumer(in.createQueue("products"))) {
            events.send(out,"m3","C");
            assertThat(receiver.receive(3000).getJMSRedelivered()).isFalse();
            events.finish(in,false);
            var again = receiver.receive(6000);
            assertThat(again).as("Посмотри, как LocalBus создаёт сессию.").isNotNull();
            assertThat(again.getJMSRedelivered()).isTrue();
            assertThat(again.getStringProperty("eventId")).isEqualTo("m3");
            events.finish(in,true);
            assertThat(receiver.receive(250)).isNull();
        }
    }

    @Test
    @DisplayName("Шаг 5 · Обработка одного сообщения")
    void step05() throws Exception {
        try (var out = bus.session(); var in = bus.session()) {
            events.get("D", () -> "old", 60);
            events.send(out,"m4","D");
            assertThat(events.receive(in)).as("Пустая очередь и повтор события различаются.").isTrue();
            assertThat(events.get("D", () -> "new", 60)).isEqualTo("new");
            events.send(out,"m4","D");
            assertThat(events.receive(in)).isTrue();
            assertThat(cards.get("D")).isEqualTo("new");
            assertThat(events.receive(in)).isFalse();
        }
    }
}
