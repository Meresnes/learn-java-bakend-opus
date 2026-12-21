package course.ch19;

import java.util.*;
import java.util.function.*;

public class Pipeline {
    public static class RequestRO {
        public String code;
        public int stock;
    }

    public static class Context {
        public final String code;
        public final int stock;
        public ResultDTO result;

        public Context(String code, int stock) {
            this.code = code;
            this.stock = stock;
        }
    }

    public static class ProductPO {
        public final String sku;
        public final int quantity;
        public ProductPO(String sku, int quantity) {
            this.sku = sku;
            this.quantity = quantity;
        }
    }

    public static class ResultDTO {
        public final long id;
        public ResultDTO(long id) { this.id = id; }
    }

    public static class ResponseRO {
        public final String key;
        public ResponseRO(String key) { this.key = key; }
    }

    public interface Dao { long save(ProductPO row); }
    public interface Executor { void execute(Context context); }
    public enum Segment { CHECK, WRITE }

    // ШАГ 1 · Граница REST ───────────────────────────
    /**
     * Создай контекст запроса с очищенным кодом и исходным остатком. Для null вместо кода подставь пустую строку. Не меняй вход.
     * Пример — пробелы вокруг A ⇒ A / null ⇒ пустая строка.
     * Подсказка — У контекста собственный срок жизни.
     */
    public Context context(RequestRO input) {
        return new Context(input.code == null ? "" : input.code.strip(), input.stock);
    }

    // ШАГ 2 · Команда проверки ───────────────────────────
    /**
     * Верни этап проверки. Пустой или пробельный код и отрицательный остаток отклоняй через IllegalArgumentException с именем поля. Результат не заполняй.
     * Пример — пустой код ⇒ code / stock=-1 ⇒ stock.
     * Подсказка — Проверка должна сработать при исполнении команды.
     */
    public Executor validate() {
        return c -> {
            if (c.code.isBlank()) throw new IllegalArgumentException("code");
            if (c.stock < 0) throw new IllegalArgumentException("stock");
        };
    }

    // ШАГ 3 · Адаптация для DAO ───────────────────────────
    /**
     * Верни исполнителя записи. При выполнении передай DAO один ProductPO и положи полученный id в результат контекста.
     * Пример — A и 2 ⇒ sku=A, quantity=2 / DAO вернул 17 ⇒ result.id=17.
     * Подсказка — Данные хранилища и результат сервиса имеют разные контракты.
     */
    public Executor persist(Dao dao) {
        return c -> c.result = new ResultDTO(dao.save(new ProductPO(c.code, c.stock)));
    }

    // ШАГ 4 · Составной этап ───────────────────────────
    /**
     * Собери группу с неизменным порядком на момент сборки. Передавай один контекст всем этапам. При первой ошибке прерви работу и пробрось её.
     * Пример — 1, ошибка, 3 ⇒ выполнен 1, затем ошибка / пустая группа ⇒ нет действий.
     * Подсказка — Не храни изменяемый список вызывающей стороны.
     */
    public Executor group(List<Executor> steps) {
        List<Executor> snapshot = List.copyOf(steps);
        return c -> {
            for (Executor step : snapshot) step.execute(c);
        };
    }

    // ШАГ 5 · Наблюдатели и декоратор ───────────────────────────
    /**
     * Оберни исполнителя. После успешного завершения при наличии результата передай его каждому подписчику по порядку. Ошибку делегата передай без оповещения.
     * Пример — успех и 2 слушателя ⇒ 2 уведомления / сбой ⇒ 0 уведомлений.
     * Подсказка — Уведомление зависит от успеха вызова.
     */
    public Executor observed(Executor delegate, List<Consumer<ResultDTO>> listeners) {
        return c -> {
            delegate.execute(c);
            if (c.result != null) listeners.forEach(l -> l.accept(c.result));
        };
    }

    // ШАГ 6 · Сборка сегментов ───────────────────────────
    /**
     * Собери CHECK перед WRITE с исполнителями предыдущих шагов. Верни ResponseRO с ключом P-id. При ошибке проверки не вызывай DAO.
     * Пример — stock=-1 ⇒ ноль записей / id=42 ⇒ P-42.
     * Подсказка — Отсутствие записи проверяй счётчиком вызовов.
     */
    public ResponseRO save(RequestRO input, Dao dao) {
        Map<Segment, Executor> stages = new EnumMap<>(Segment.class);
        stages.put(Segment.CHECK, validate());
        stages.put(Segment.WRITE, persist(dao));
        Context c = context(input);
        group(List.of(stages.get(Segment.CHECK), stages.get(Segment.WRITE))).execute(c);
        return new ResponseRO("P-" + c.result.id);
    }
}
