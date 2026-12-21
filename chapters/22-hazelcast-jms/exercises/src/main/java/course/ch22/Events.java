package course.ch22;

import javax.jms.*;
import com.hazelcast.map.IMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class Events {
    private final IMap<String,String> cards;
    private final IMap<String,Boolean> seen;

    public Events(IMap<String,String> cards, IMap<String,Boolean> seen) {
        this.cards = cards;
        this.seen = seen;
    }

    // ШАГ 1 · Чтение с TTL ───────────────────────────
    /**
     * Верни значение из кеша. При промахе один раз вызови источник и сохрани результат на заданное положительное число секунд. Источник возвращает непустое значение.
     * Пример — первое чтение ⇒ источник / повтор до истечения TTL ⇒ кеш.
     * Подсказка — На попадании не вызывай поставщика.
     */
    public String get(String code, Supplier<String> load, int seconds) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ШАГ 2 · Отправка события ───────────────────────────
    /**
     * Отправь TextMessage в очередь products. Помести код в тело и идентификатор в свойство eventId. Зафиксируй транзакцию отправителя и оставь сессию открытой.
     * Пример — m1,A ⇒ тело A и eventId=m1 / после фиксации ⇒ сообщение доступно получателю.
     * Подсказка — Создание сообщения само по себе не отправляет его.
     */
    public void send(Session session, String id, String code) throws JMSException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ШАГ 3 · Безопасный повтор ───────────────────────────
    /**
     * Для первого события удали только указанную карточку, запомни успешную обработку на час и верни true. Для повтора с тем же id верни false и не меняй кеш.
     * Пример — m2 для A ⇒ A удалён / повтор m2 после загрузки ⇒ свежий A остался.
     * Подсказка — Идентификатор события и ключ товара имеют разные назначения.
     */
    public boolean invalidate(String id, String code) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ШАГ 4 · Откат доставки ───────────────────────────
    /**
     * Заверши текущую транзакцию получателя. Успех подтверждает доставку, сбой позволяет брокеру повторить её.
     * Пример — false ⇒ повтор с JMSRedelivered / true ⇒ сообщение снято с очереди.
     * Подсказка — Посмотри, как LocalBus создаёт сессию.
     */
    public void finish(Session session, boolean success) throws JMSException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ШАГ 5 · Обработка одного сообщения ───────────────────────────
    /**
     * Обработай одну доставку из products, включая возможный повтор. При наличии сообщения верни true после подтверждения. Без сообщения верни false примерно через секунду. При ошибке откати доставку и пробрось исключение.
     * Пример — доставка ⇒ следующая загрузка свежая / очередь пуста ⇒ false.
     * Подсказка — Пустая очередь и повтор события различаются.
     */
    public boolean receive(Session session) throws JMSException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
