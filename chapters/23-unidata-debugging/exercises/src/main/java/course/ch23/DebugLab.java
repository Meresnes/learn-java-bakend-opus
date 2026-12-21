package course.ch23;

import java.util.*;
import java.util.function.*;

public class DebugLab {
    public static final class State {
        public final Map<String,Integer> table = new HashMap<>();
        public final Map<String,Integer> search = new HashMap<>();
        public final List<String> trace = new ArrayList<>();
        public final Map<String,String> queries = Map.of("insertProduct", "insert into product values (?,?)",
                "updateProduct", "update product set stock=? where code=?");
    }

    // ШАГ 1 · Запрос на входе ───────────────────────────
    /**
     * Приведи код к верхнему регистру без крайних пробелов независимо от языка ОС. Сравни raw и результат в отладчике.
     * Пример —  a ⇒ A / b2 ⇒ B2.
     * Подсказка — Проверяй значение до и после преобразования.
     */
    public String key(String raw) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ШАГ 2 · Навигация по стеку ───────────────────────────
    /**
     * Верни путь от вызывающего к текущему методу по кадрам стека, перечисленным от текущего к внешнему. Не меняй вход.
     * Пример — [dao, service, rest] ⇒ [rest, service, dao] / [] ⇒ [].
     * Подсказка — Верхний кадр — место текущей остановки.
     */
    public List<String> route(List<String> frames) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ШАГ 3 · Подготовка индекса ───────────────────────────
    /**
     * Запиши prepare в трассу и верни отдельный снимок из одной пары код и остаток. Не изменяй таблицу или поиск.
     * Пример — A,8 ⇒ снимок A=8 / поиск ⇒ без изменений.
     * Подсказка — Подготовка данных не означает публикацию.
     */
    public Map<String,Integer> prepare(State db, String code, int stock) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ШАГ 4 · Ключ SQL ───────────────────────────
    /**
     * Выбери ключ insertProduct для нового товара и updateProduct для существующего. Запиши выбранный ключ в trace, обнови таблицу и верни текст запроса из queries.
     * Пример — новый K ⇒ insert / K с остатком 0 уже есть ⇒ update.
     * Подсказка — Нулевой остаток не означает отсутствие товара.
     */
    public String persist(State db, String code, int stock) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ШАГ 5 · Потерянное обновление ───────────────────────────
    /**
     * Исправь дефект повторного сохранения. После второго вызова таблица и поиск должны совпасть. Отрицательный остаток отклоняй до любых действий через IllegalArgumentException. Порядок действий для верного входа сохранён.
     * Пример — A=3 затем A=9 ⇒ обе карты A=9 / A=-1 ⇒ прежнее состояние.
     * Подсказка — Сравни первую и вторую остановку на одной строке.
     */
    public void save(State db, String raw, int stock) {
        // твой код здесь ↓
        String code = key(raw);
        if (stock < 0) throw new IllegalArgumentException("stock");
        Map<String,Integer> pending = prepare(db,code,stock);
        persist(db,code,stock);
        pending.forEach(db.search::putIfAbsent);
        db.trace.add("publish");
    }
}
