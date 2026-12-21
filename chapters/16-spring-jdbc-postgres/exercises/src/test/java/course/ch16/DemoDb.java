package course.ch16;

import java.util.function.Consumer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;

/** Отдельная временная база для запуска примеров из теории. */
public final class DemoDb {
    public static void run(Consumer<JdbcTemplate> example) {
        try (var db = new PostgreSQLContainer<>("postgres:16-alpine")) {
            db.start();
            example.accept(connect(db));
        }
    }

    static JdbcTemplate connect(PostgreSQLContainer<?> db) {
        return new JdbcTemplate(new DriverManagerDataSource(
                db.getJdbcUrl(), db.getUsername(), db.getPassword()));
    }
}
