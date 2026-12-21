package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@DisplayName("Урок 3 · CTE, оконные функции и план запроса")
class ReportsTest extends PgTest {
    private Reports reports;

    @BeforeEach
    void prepare() {
        reports = new Reports(jdbc);
    }

    @Test
    @DisplayName("Шаг 1 · Отчёт с промежуточной таблицей")
    void step01() throws Exception {
        assertThat(reports.active(1)).as("Фильтр применяется к сумме движений за период.").containsExactly("A", "B");
        assertThat(reports.active(2)).containsExactly("A");
        jdbc.update("insert into stock_change values (5,'C',5)");
        assertThat(reports.active(0)).containsExactly("A", "C", "B");
    }

    @Test
    @DisplayName("Шаг 2 · Накопительная сумма")
    void step02() throws Exception {
        assertThat(reports.balances("A")).as("Одна запись журнала даёт одну строку результата.").containsExactly(4L, 5L);
        assertThat(reports.balances("B")).containsExactly(2L, 1L);
        assertThat(reports.balances("C")).isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · Последнее движение каждого товара")
    void step03() throws Exception {
        assertThat(reports.latest()).as("Самое позднее движение не обязательно самое большое по сумме.").containsExactly(3, 4);
        jdbc.update("insert into stock_change values (7,'A',-2)");
        assertThat(reports.latest()).containsExactly(7, 4);
    }

    @Test
    @DisplayName("Шаг 4 · Индекс для истории")
    void step04() throws Exception {
        reports.index();
        reports.index();
        String ddl = jdbc.queryForObject("select indexdef from pg_indexes where schemaname=current_schema() "
                + "and indexname='ix_history'", String.class);
        assertThat(ddl).as("Порядок ключей важен для поиска по префиксу.").containsIgnoringCase("on public.stock_change using btree (code, id DESC)");
    }

    @Test
    @DisplayName("Шаг 5 · Проверка фактического плана")
    void step05() throws Exception {
        String plan = String.join("\n", reports.plan("A"));
        assertThat(plan).as("Стоимость плана и реальное число строк — разные показатели.").contains("actual", "rows=2 loops=1", "Buffers:", "stock_change");
        assertThat(String.join("\n", reports.plan("none"))).contains("rows=0 loops=1");
    }
}
