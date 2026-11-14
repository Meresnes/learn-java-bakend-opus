package hub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Общая основа приёмочных тестов Library Hub. Этот файл менять не нужно.
 *
 * <ul>
 *   <li>PostgreSQL поднимает Testcontainers (нужен Docker Desktop), один контейнер на все тесты;</li>
 *   <li>перед каждым тестом Flyway пересоздаёт схему по твоим миграциям, затем заново выполняются
 *       все ApplicationRunner и CommandLineRunner приложения — так появляется администратор из настроек;</li>
 *   <li>часы приложения (бин java.time.Clock) показывают 1 марта 2026 года, тест может их перевести.</li>
 * </ul>
 */
@SpringBootTest(
        classes = {LibraryHubApplication.class, HubTestBase.TestSupport.class},
        properties = {
                "spring.flyway.clean-disabled=false",
                "spring.flyway.schemas=public",
                "spring.flyway.default-schema=public",
                "spring.jpa.properties.hibernate.generate_statistics=true",
                "app.admin.username=admin",
                "app.admin.password=admin-password"
        })
@AutoConfigureMockMvc
public abstract class HubTestBase {

    protected static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    /** Часы, которые тест может переводить. */
    public static class MutableClock extends Clock {
        private Instant now = TODAY.atStartOfDay(ZoneOffset.UTC).plusHours(10).toInstant();

        public void set(LocalDate date) {
            now = date.atStartOfDay(ZoneOffset.UTC).plusHours(10).toInstant();
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    @TestConfiguration
    static class TestSupport {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock();
        }

        /** При старте схема создаётся с нуля: правки в миграциях не ломают запуск из-за старой истории. */
        @Bean
        FlywayMigrationStrategy cleanMigrate() {
            return flyway -> {
                flyway.clean();
                flyway.migrate();
            };
        }
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected ObjectMapper json;

    @Autowired
    protected MutableClock clock;

    @Autowired
    private Flyway flyway;

    @Autowired
    private ApplicationContext context;

    @Autowired
    private ObjectProvider<ApplicationRunner> applicationRunners;

    @Autowired
    private ObjectProvider<CommandLineRunner> commandLineRunners;

    @BeforeEach
    void recreateDatabase() throws Exception {
        flyway.clean();
        flyway.migrate();
        clock.set(TODAY);
        for (ApplicationRunner runner : applicationRunners.orderedStream().toList()) {
            runner.run(new DefaultApplicationArguments());
        }
        for (CommandLineRunner runner : commandLineRunners.orderedStream().toList()) {
            runner.run();
        }
    }

    // ───────────────────────── помощники ─────────────────────────

    protected JsonNode body(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }

    protected MockHttpServletRequestBuilder withJson(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return request.contentType(MediaType.APPLICATION_JSON)
                .content(body instanceof String s ? s : json.writeValueAsString(body));
    }

    protected static MockHttpServletRequestBuilder as(String token, MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + token);
    }

    /** Вход через API, возвращает токен. */
    protected String login(String username, String password) throws Exception {
        MvcResult result = mvc.perform(withJson(post("/api/auth/login"),
                java.util.Map.of("username", username, "password", password))).andReturn();
        if (result.getResponse().getStatus() != 200) {
            throw new AssertionError("Вход " + username + " должен работать (этап 2), а ответ: "
                    + result.getResponse().getStatus() + " " + result.getResponse().getContentAsString());
        }
        return body(result).path("token").asText();
    }

    protected String admin() throws Exception {
        return login("admin", "admin-password");
    }

    /** Регистрирует читателя через API и возвращает его токен. */
    protected String reader(String username) throws Exception {
        MvcResult result = mvc.perform(withJson(post("/api/auth/register"),
                java.util.Map.of("username", username, "password", username + "-password"))).andReturn();
        if (result.getResponse().getStatus() != 201) {
            throw new AssertionError("Регистрация " + username + " должна работать (этап 2), а ответ: "
                    + result.getResponse().getStatus() + " " + result.getResponse().getContentAsString());
        }
        return login(username, username + "-password");
    }

    // ─────── данные напрямую в базу (схема описана в SPEC.md, этап 1) ───────

    protected long insertAuthor(String name) {
        return jdbc.queryForObject("INSERT INTO authors (name) VALUES (?) RETURNING id", Long.class, name);
    }

    protected long insertBook(String isbn, String title, int year, int copies, long... authorIds) {
        long id = jdbc.queryForObject(
                "INSERT INTO books (isbn, title, published_year, total_copies) VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, isbn, title, year, copies);
        for (long authorId : authorIds) {
            jdbc.update("INSERT INTO book_authors (book_id, author_id) VALUES (?, ?)", id, authorId);
        }
        return id;
    }

    protected long userId(String username) {
        return jdbc.queryForObject("SELECT id FROM users WHERE username = ?", Long.class, username);
    }

    protected long insertLoan(String username, long bookId, LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        return jdbc.queryForObject("""
                INSERT INTO loans (user_id, book_id, borrowed_on, due_on, returned_on)
                VALUES (?, ?, ?, ?, ?) RETURNING id""", Long.class, userId(username), bookId, borrowedOn, dueOn, returnedOn);
    }

    protected int count(String table) {
        Integer count = jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
        return count == null ? 0 : count;
    }

    protected static List<String> texts(JsonNode array, String field) {
        List<String> result = new java.util.ArrayList<>();
        array.forEach(node -> result.add(node.path(field).asText()));
        return result;
    }

    protected ApplicationContext context() {
        return context;
    }
}
