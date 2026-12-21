package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;

public class Reports {
    private final JdbcTemplate jdbc;

    public Reports(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ШАГ 1 · Отчёт с промежуточной таблицей ───────────────────────────
    /**
     * Составь SQL-отчёт с именованным промежуточным результатом. Верни коды из журнала с суммой изменений не ниже minimum. Сортируй по убыванию суммы, при равенстве по коду.
     * Пример. minimum=1 ⇒ A,B / minimum=2 ⇒ A.
     * Подсказка. Фильтр применяется к сумме движений за период.
     */
    public List<String> active(int minimum) {
        String sql = "with totals as (select code, sum(delta) as net from stock_change group by code) "
                + "select code from totals where net >= ? order by net desc, code";
        return jdbc.queryForList(sql, String.class, minimum);
    }

    // ШАГ 2 · Накопительная сумма ───────────────────────────
    /**
     * Для каждого движения выбранного товара верни накопленную сумму delta с начала журнала по эту строку. Вычисление выполни в SQL. Порядок по возрастанию id.
     * Пример. A ⇒ [4, 5] / B ⇒ [2, 1] / C ⇒ [].
     * Подсказка. Одна запись журнала даёт одну строку результата.
     */
    public List<Long> balances(String code) {
        String sql = "select sum(delta) over (order by id rows between unbounded preceding and current row) "
                + "from stock_change where code = ? order by id";
        return jdbc.queryForList(sql, Long.class, code);
    }

    // ШАГ 3 · Последнее движение каждого товара ───────────────────────────
    /**
     * Пронумеруй в SQL движения каждого товара от самого нового. Верни id первых движений в порядке кода товара. Не включай товары без движений.
     * Пример. исходный журнал ⇒ [3, 4] / добавили A с id=7 ⇒ [7, 4].
     * Подсказка. Самое позднее движение не обязательно самое большое по сумме.
     */
    public List<Integer> latest() {
        String sql = "with ranked as (select id, code, "
                + "row_number() over (partition by code order by id desc) as rn from stock_change) "
                + "select id from ranked where rn=1 order by code";
        return jdbc.queryForList(sql, Integer.class);
    }

    // ШАГ 4 · Индекс для истории ───────────────────────────
    /**
     * Создай индекс ix_history для поиска по равенству code и чтения id от новых к старым. Используй обычный B-tree с code по возрастанию и id по убыванию. Повторный запуск должен быть допустим.
     * Пример. первый запуск ⇒ индекс создан / второй ⇒ без ошибки.
     * Подсказка. Порядок ключей важен для поиска по префиксу.
     */
    public void index() {
        jdbc.execute("create index if not exists ix_history on stock_change(code, id desc)");
    }

    // ШАГ 5 · Проверка фактического плана ───────────────────────────
    /**
     * Верни строки фактического плана PostgreSQL со статистикой буферов для чтения id движений заданного товара по убыванию id. Передавай code как значение параметра.
     * Пример. A ⇒ фактически 2 строки / неизвестный код ⇒ 0 строк.
     * Подсказка. Стоимость плана и реальное число строк — разные показатели.
     */
    public List<String> plan(String code) {
        String sql = "explain (analyze, buffers, timing off) "
                + "select id from stock_change where code = ? order by id desc";
        return jdbc.queryForList(sql, String.class, code);
    }
}
