package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · Импорт с продолжением после сбоя")
class ImportJobTest {
    private static final org.testcontainers.containers.PostgreSQLContainer<?> pg =
            new org.testcontainers.containers.PostgreSQLContainer<>("postgres:16-alpine");
    private static BatchRuntime rt;
    private final ImportJob importer = new ImportJob();

    @BeforeAll static void start() throws Exception {
        pg.start();
        rt = new BatchRuntime(new org.springframework.jdbc.datasource.DriverManagerDataSource(
                pg.getJdbcUrl(),pg.getUsername(),pg.getPassword()));
        rt.db.execute("create table product(code text primary key, writes int default 1)");
    }
    @BeforeEach void reset() { rt.db.execute("truncate product"); }
    @AfterAll static void stop() { pg.stop(); }

    @Test
    @DisplayName("Шаг 1 · Идентичность запуска")
    void step01() throws Exception {
        var a = importer.params("x");
        assertThat(a.getString("file")).as("Случайная метка времени мешает возобновлению.").isEqualTo("x");
        assertThat(a.getParameters().get("file").isIdentifying()).isTrue();
        assertThat(importer.params("x")).isEqualTo(a);
        assertThat(importer.params("y")).isNotEqualTo(a);
    }

    @Test
    @DisplayName("Шаг 2 · Преобразование строки")
    void step02() throws Exception {
        var processor = importer.normalize();
        assertThat(processor.process(" ab ")).as("Отфильтрованная строка и отклонённая строка учитываются по-разному.").isEqualTo("AB");
        assertThatThrownBy(() -> processor.process(" ")).isInstanceOf(ImportJob.InvalidRow.class);
    }

    @Test
    @DisplayName("Шаг 3 · Запись порции")
    void step03() throws Exception {
        var out = importer.writer(rt.db);
        out.write(List.of("A","B"));
        out.write(List.of("B"));
        assertThat(rt.db.queryForList("select writes from product order by code", Integer.class))
                .as("Счётчик нужен, чтобы заметить повторную обработку.").containsExactly(1,2);
    }

    @Test
    @DisplayName("Шаг 4 · Политика ошибок")
    void step04() throws Exception {
        int[] attempts = {0};
        var step = importer.step(rt, new Rows(List.of("A"," ","B")), value -> {
            if (value.equals("A") && ++attempts[0] == 1) throw new ImportJob.Temporary();
            return importer.normalize().process(value);
        });
        var execution = rt.launcher.run(rt.jobs.get("policy").start(step).build(), importer.params("one"));
        assertThat(execution.getStatus()).as("Лимит пропусков относится ко всему шагу.").isEqualTo(BatchStatus.COMPLETED);
        assertThat(execution.getStepExecutions().iterator().next().getSkipCount()).isEqualTo(1);
        assertThat(attempts[0]).isGreaterThanOrEqualTo(2);
        assertThat(rt.db.queryForObject("select count(*) from product", Integer.class)).isEqualTo(2);
    }

    @Test
    @DisplayName("Шаг 5 · Перезапуск после отката")
    void step05() throws Exception {
        var rows = List.of("A","B","C","D");
        var first = importer.run(rt,"v1",rows,v -> {
            if (v.equals("D")) throw new IllegalStateException("stop");
            return v;
        });
        assertThat(first.getStatus()).as("Не меняй имя шага между попытками.").isEqualTo(BatchStatus.FAILED);
        assertThat(rt.db.queryForList("select code from product order by code", String.class)).containsExactly("A","B");
        var next = importer.run(rt,"v1",rows,importer.normalize());
        assertThat(next.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(next.getJobInstance()).isEqualTo(first.getJobInstance());
        assertThat(next.getId()).isNotEqualTo(first.getId());
        assertThat(rt.db.queryForList("select writes from product", Integer.class)).containsExactly(1,1,1,1);
    }
}
