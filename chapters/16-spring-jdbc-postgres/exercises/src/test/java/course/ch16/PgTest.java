package course.ch16;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

abstract class PgTest {
    @Container
    static final PostgreSQLContainer<?> DB = new PostgreSQLContainer<>("postgres:16-alpine");

    JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        jdbc = DemoDb.connect(DB);
        jdbc.execute("drop table if exists product, audit_log, stock_change");
        jdbc.execute(Sql.get("schema"));
        jdbc.execute("create table audit_log (note text not null)");
        jdbc.execute("create table stock_change (id int primary key, code text, delta int)");
        jdbc.update("insert into product values ('A','Чай',5), ('B','Кофе',2), ('C','Сок',0)");
        jdbc.update("insert into stock_change values (1,'A',4),(2,'B',2),(3,'A',1),(4,'B',-1)");
    }
}
