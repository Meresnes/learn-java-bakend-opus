package course.ch12.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Готовый код. Маленький API, которое разворачивается в этой главе. */
@RestController
public class StatsController {

    private static final Logger log = LoggerFactory.getLogger(StatsController.class);

    private final JdbcClient jdbc;
    private final String appName;

    public StatsController(JdbcClient jdbc, @Value("${spring.application.name}") String appName) {
        this.jdbc = jdbc;
        this.appName = appName;
    }

    @GetMapping("/api/stats")
    public Map<String, Object> stats() {
        long books = jdbc.sql("SELECT count(*) FROM books").query(Long.class).single();
        log.info("Stats requested: {} books", books);           // параметр {} вместо склейки строк
        return Map.of("app", appName, "books", books);
    }
}
