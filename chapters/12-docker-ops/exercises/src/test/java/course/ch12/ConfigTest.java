package course.ch12;

import course.ch12.config.AppProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
@ExtendWith(OutputCaptureExtension.class)
class ConfigTest extends Ch12TestBase {

    private static final String UUID = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

    private static PropertySource<?> yaml(String file) throws IOException {
        ClassPathResource resource = new ClassPathResource(file);
        assertThat(resource.exists()).as("нет файла src/main/resources/" + file).isTrue();
        List<PropertySource<?>> sources = new YamlPropertySourceLoader().load(file, resource);
        assertThat(sources).as(file + " пустой").isNotEmpty();
        return sources.get(0);
    }

    private static Map<String, Object> prodEnvironment() {
        Map<String, Object> env = new HashMap<>();
        env.put("DB_URL", POSTGRES.getJdbcUrl());
        env.put("DB_USER", POSTGRES.getUsername());
        env.put("DB_PASSWORD", POSTGRES.getPassword());
        env.put("JWT_SECRET", "prod-secret-prod-secret-prod-secret-0001");
        env.put("STORAGE_DIR", STORAGE.toString());
        return env;
    }

    private static ConfigurableApplicationContext startProd(Map<String, Object> env) {
        return new SpringApplicationBuilder(Ch12Application.class)
                .profiles("prod")
                .web(WebApplicationType.NONE)
                .properties(env)
                .run();
    }

    @Test
    @DisplayName("Шаг 1 · профили: dev по умолчанию с локальной базой; prod берёт базу и секреты из переменных окружения")
    void step01_profiles() throws IOException {
        assertThat(yaml("application.yml").getProperty("spring.profiles.default"))
                .as("профиль по умолчанию").isEqualTo("dev");

        PropertySource<?> dev = yaml("application-dev.yml");
        assertThat(String.valueOf(dev.getProperty("spring.datasource.url")))
                .contains("localhost:5432/course").contains("currentSchema=ch12");
        assertThat(dev.getProperty("spring.datasource.username")).isEqualTo("course");
        assertThat(dev.getProperty("spring.flyway.schemas")).isEqualTo("ch12");
        assertThat(String.valueOf(dev.getProperty("app.jwt-secret"))).as("секрет для разработки").hasSizeGreaterThanOrEqualTo(32);
        assertThat(dev.getProperty("app.storage-dir")).isNotNull();

        try (ConfigurableApplicationContext prod = startProd(prodEnvironment())) {
            assertThat(prod.getEnvironment().getProperty("spring.datasource.url")).isEqualTo(POSTGRES.getJdbcUrl());
            assertThat(prod.getEnvironment().getProperty("spring.datasource.username")).isEqualTo(POSTGRES.getUsername());
            assertThat(prod.getEnvironment().getProperty("app.jwt-secret")).startsWith("prod-secret");
            assertThat(prod.getEnvironment().getProperty("app.storage-dir")).isEqualTo(STORAGE.toString());
        }

        Map<String, Object> noDatabase = prodEnvironment();
        noDatabase.remove("DB_URL");
        assertThatThrownBy(() -> startProd(noDatabase).close())
                .as("в prod без DB_URL приложение не должно стартовать с какой-то базой по умолчанию")
                .isInstanceOf(Exception.class);
    }

    /** Без @Configuration: иначе @SpringBootTest принял бы этот класс за настройки всего приложения. */
    @EnableConfigurationProperties(AppProperties.class)
    static class PropertiesOnly {
    }

    private final ApplicationContextRunner properties = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesOnly.class)
            .withPropertyValues(
                    "app.name=Library",
                    "app.jwt-secret=test-secret-test-secret-test-secret-0001",
                    "app.max-loans-per-user=5",
                    "app.storage-dir=/tmp/exports");

    @Test
    @DisplayName("Шаг 2 · AppProperties: настройки app.* в типизированном виде; неверные значения не дают стартовать")
    void step02_appProperties() {
        properties.run(context -> {
            assertThat(context).hasNotFailed();
            AppProperties app = context.getBean(AppProperties.class);
            assertThat(app.name()).isEqualTo("Library");
            assertThat(app.maxLoansPerUser()).isEqualTo(5);
            assertThat(app.storageDir()).isEqualTo(Path.of("/tmp/exports"));
        });
        properties.withPropertyValues("app.jwt-secret=short").run(context ->
                assertThat(context).as("секрет короче 32 символов").hasFailed());
        properties.withPropertyValues("app.jwt-secret=").run(context ->
                assertThat(context).as("пустой секрет").hasFailed());
        properties.withPropertyValues("app.max-loans-per-user=0").run(context ->
                assertThat(context).as("лимит выдач 0").hasFailed());
        properties.withPropertyValues("app.max-loans-per-user=21").run(context ->
                assertThat(context).as("лимит выдач 21").hasFailed());
        properties.withPropertyValues("app.name= ").run(context ->
                assertThat(context).as("пустое имя").hasFailed());
    }

    @Test
    @DisplayName("Шаг 3 · номер запроса: в заголовке X-Request-Id ответа и в каждой строке лога этого запроса")
    void step03_requestId(CapturedOutput output) throws Exception {
        mvc.perform(get("/api/stats").header("X-Request-Id", "abc-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books").value(3))
                .andExpect(header().string("X-Request-Id", "abc-123"));
        assertThat(output.getOut()).as("строка лога контроллера с номером запроса")
                .containsPattern("\\[abc-123].*Stats requested: 3 books");
        assertThat(MDC.get("requestId")).as("после запроса номер убран из MDC").isNull();

        mvc.perform(get("/api/stats"))
                .andExpect(header().string("X-Request-Id", matchesPattern(UUID)));
        mvc.perform(get("/api/stats").header("X-Request-Id", "evil\nINFO fake log line"))
                .andExpect(header().string("X-Request-Id", matchesPattern(UUID)));
        assertThat(output.getOut()).doesNotContain("fake log line");
    }
}
