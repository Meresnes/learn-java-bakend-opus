package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@DisplayName("Урок 2 · Транзакции импорта и блокировки")
class ImportServiceTest extends PgTest {
    private ImportService service;
    private TransactionTemplate outer;

    @BeforeEach
    void prepare() {
        service = new ImportService(jdbc);
        outer = new TransactionTemplate(new DataSourceTransactionManager(jdbc.getDataSource()));
    }

    private int stock() {
        return jdbc.queryForObject("select stock from product where code='A'", Integer.class);
    }

    @Test
    @DisplayName("Шаг 1 · Всё или ничего")
    void step01() throws Exception {
        Product good = new Product("D", "Вода", 4);
        Product bad = new Product("E", "Соль", -1);
        assertThatThrownBy(() -> service.load(List.of(good, bad)))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThat(jdbc.queryForObject("select count(*) from product", Integer.class)).as("Граница должна охватывать весь список.").isEqualTo(3);
        service.load(List.of(good));
        assertThat(jdbc.queryForObject("select stock from product where code='D'", Integer.class)).isEqualTo(4);
    }

    @Test
    @DisplayName("Шаг 2 · Пробный запуск")
    void step02() throws Exception {
        assertThat(service.preview(List.of(new Product("D", "Рис", 1)))).as("Вернуть размер списка без обращения к БД недостаточно.").isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from product", Integer.class)).isEqualTo(3);
        assertThatThrownBy(() -> service.preview(List.of(new Product("A", "A", 0))))
                .isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
    }

    @Test
    @DisplayName("Шаг 3 · Независимый журнал")
    void step03() throws Exception {
        outer.executeWithoutResult(s -> {
            jdbc.update("update product set stock=9 where code='A'");
            service.note("попытка");
            s.setRollbackOnly();
        });
        assertThat(stock()).as("У сообщения и импорта разные границы фиксации.").isEqualTo(5);
        assertThat(jdbc.queryForList("select note from audit_log", String.class)).containsExactly("попытка");
    }

    @Test
    @DisplayName("Шаг 4 · Согласованный снимок")
    void step04() throws Exception {
        service.snapshot().executeWithoutResult(s -> {
            assertThat(jdbc.queryForObject("show transaction_isolation", String.class)).as("Проверь настройки внутри реальной транзакции PostgreSQL.")
                    .isEqualTo("repeatable read");
            assertThat(jdbc.queryForObject("show transaction_read_only", String.class)).isEqualTo("on");
            assertThat(stock()).isEqualTo(5);
            outer.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            outer.executeWithoutResult(other -> jdbc.update("update product set stock=8 where code='A'"));
            assertThat(stock()).isEqualTo(5);
        });
        assertThat(stock()).isEqualTo(8);
    }

    @Test
    @DisplayName("Шаг 5 · Резервирование строки")
    void step05() throws Exception {
        outer.executeWithoutResult(s -> {
            assertThat(service.lock("A")).as("Блокировку должна удерживать транзакция вызывающего кода.").isEqualTo(5);
            var other = new TransactionTemplate(new DataSourceTransactionManager(jdbc.getDataSource()));
            other.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            assertThatThrownBy(() -> other.executeWithoutResult(t -> {
                // Превышение времени команды даёт 57014, конфликт NOWAIT — 55P03.
                jdbc.execute("set local statement_timeout = '1s'");
                assertThat(service.lock("B")).isEqualTo(2);
                service.lock("A");
            })).hasRootCauseInstanceOf(java.sql.SQLException.class)
                    .rootCause().extracting(e -> ((java.sql.SQLException) e).getSQLState()).isEqualTo("55P03");
        });
        outer.executeWithoutResult(s -> assertThat(service.lock("A")).isEqualTo(5));
    }
}
