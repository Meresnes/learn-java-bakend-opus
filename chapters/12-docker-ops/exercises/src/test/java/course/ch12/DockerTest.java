package course.ch12;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверки урока 3. Этот файл менять не нужно.
 *
 * Тесты собирают твой образ настоящим docker build и запускают его. Нужен Docker Desktop;
 * первый запуск скачивает базовый образ и идёт дольше.
 */
@DisplayName("Урок 3")
class DockerTest {

    private static final Path MODULE = Path.of(System.getProperty("ch12.moduleDir", "."));
    private static final String SRC_ROOT = System.getProperty("ch12.srcRoot", "exercises");
    private static final String IMAGE = "course-ch12-app:test";

    private record Result(int exitCode, String output) {
    }

    private static Result run(Map<String, String> env, String... command) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command).directory(MODULE.toFile()).redirectErrorStream(true);
        builder.environment().putAll(env);
        Process process = builder.start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (!process.waitFor(10, TimeUnit.MINUTES)) {
            process.destroyForcibly();
            throw new AssertionError("Команда не завершилась за 10 минут: " + String.join(" ", command));
        }
        return new Result(process.exitValue(), output);
    }

    private static Result run(String... command) throws Exception {
        return run(Map.of(), command);
    }

    private static String tail(String text) {
        return text.length() > 3000 ? "…" + text.substring(text.length() - 3000) : text;
    }

    private static List<String> instructions(Path dockerfile) throws IOException {
        List<String> result = new ArrayList<>();
        for (String line : Files.readAllLines(dockerfile)) {
            String trimmed = line.strip();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                result.add(trimmed);
            }
        }
        return result;
    }

    @Test
    @DisplayName("Шаг 1 · Dockerfile: многоступенчатая сборка на JRE, не root; контейнер стартует в prod и отвечает health UP")
    void step01_dockerfile() throws Exception {
        Path dockerfile = MODULE.resolve(SRC_ROOT).resolve("Dockerfile");
        assertThat(dockerfile).as("нет файла " + SRC_ROOT + "/Dockerfile").exists();
        List<String> lines = instructions(dockerfile);
        List<String> froms = lines.stream().filter(l -> l.toUpperCase().startsWith("FROM ")).toList();
        assertThat(froms).as("стадии сборки (инструкции FROM)").hasSizeGreaterThanOrEqualTo(2);
        assertThat(froms.get(froms.size() - 1).toLowerCase()).as("итоговый образ — на JRE, а не на JDK").contains("jre");
        assertThat(lines).as("приложение слушает порт 8080").anyMatch(l -> l.toUpperCase().matches("EXPOSE\\s+8080.*"));

        Result build = run("docker", "build", "-f", SRC_ROOT + "/Dockerfile", "-t", IMAGE, ".");
        assertThat(build.exitCode()).as("docker build упал:\n" + tail(build.output())).isZero();

        Result user = run("docker", "image", "inspect", "--format", "{{.Config.User}}", IMAGE);
        assertThat(user.output().strip()).as("пользователь, от которого работает приложение в образе")
                .isNotBlank().isNotEqualTo("root").isNotEqualTo("0");

        PostgreSQLContainer<?> postgres = Ch12TestBase.POSTGRES;
        String dbUrl = "jdbc:postgresql://host.docker.internal:" + postgres.getFirstMappedPort() + "/" + postgres.getDatabaseName();
        String name = "course-ch12-test-" + System.nanoTime();
        Result started = run("docker", "run", "-d", "--name", name,
                "--add-host=host.docker.internal:host-gateway",
                "-p", "127.0.0.1::8080",
                "-e", "SPRING_PROFILES_ACTIVE=prod",
                "-e", "DB_URL=" + dbUrl,
                "-e", "DB_USER=" + postgres.getUsername(),
                "-e", "DB_PASSWORD=" + postgres.getPassword(),
                "-e", "JWT_SECRET=docker-secret-docker-secret-docker-0001",
                IMAGE);
        assertThat(started.exitCode()).as("docker run:\n" + started.output()).isZero();
        try {
            String port = run("docker", "port", name, "8080/tcp").output().strip().lines().findFirst().orElse("");
            port = port.substring(port.lastIndexOf(':') + 1);
            HttpClient http = HttpClient.newHttpClient();
            HttpRequest health = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/actuator/health"))
                    .timeout(Duration.ofSeconds(3)).build();
            Instant deadline = Instant.now().plusSeconds(90);
            String last = "нет ответа";
            while (Instant.now().isBefore(deadline)) {
                try {
                    HttpResponse<String> response = http.send(health, HttpResponse.BodyHandlers.ofString());
                    last = response.statusCode() + " " + response.body();
                    if (response.statusCode() == 200) {
                        break;
                    }
                } catch (IOException notYet) {
                    last = notYet.toString();
                }
                Thread.sleep(1000);
            }
            String logs = run("docker", "logs", name).output();
            assertThat(last).as("ответ /actuator/health из контейнера. Логи контейнера:\n" + tail(logs))
                    .startsWith("200").contains("\"status\":\"UP\"");
            assertThat(logs).as("в контейнере включён профиль prod").contains("\"prod\"");
        } finally {
            run("docker", "rm", "-f", name);
        }
    }

    @Test
    @DisplayName("Шаг 2 · compose.yaml: база со своим томом и проверкой готовности; приложение в prod ждёт базу")
    void step02_compose() throws Exception {
        Path compose = MODULE.resolve(SRC_ROOT).resolve("compose.yaml");
        assertThat(compose).as("нет файла " + SRC_ROOT + "/compose.yaml").exists();

        Result config = run(Map.of("JWT_SECRET", "compose-secret-compose-secret-compose-01"),
                "docker", "compose", "-f", SRC_ROOT + "/compose.yaml", "config", "--format", "json");
        assertThat(config.exitCode()).as("docker compose config:\n" + tail(config.output())).isZero();
        String json = config.output().substring(config.output().indexOf('{'));
        JsonNode services = new ObjectMapper().readTree(json).path("services");

        JsonNode db = services.path("db");
        assertThat(db.isMissingNode()).as("сервис db").isFalse();
        assertThat(db.path("image").asText()).startsWith("postgres:16");
        assertThat(db.path("healthcheck").path("test").toString()).as("проверка готовности базы").contains("pg_isready");
        assertThat(db.path("volumes").toString()).as("данные базы в томе")
                .contains("/var/lib/postgresql/data").contains("\"type\":\"volume\"");
        String dbName = db.path("environment").path("POSTGRES_DB").asText();
        String dbUser = db.path("environment").path("POSTGRES_USER").asText();
        String dbPassword = db.path("environment").path("POSTGRES_PASSWORD").asText();
        assertThat(dbName).as("POSTGRES_DB").isNotBlank();

        JsonNode app = services.path("app");
        assertThat(app.isMissingNode()).as("сервис app").isFalse();
        assertThat(app.path("build").path("dockerfile").asText()).as("app собирается твоим Dockerfile").endsWith("Dockerfile");
        assertThat(Path.of(app.path("build").path("context").asText()).toRealPath())
                .as("контекст сборки — папка главы, где лежит build/libs/app.jar").isEqualTo(MODULE.toRealPath());
        JsonNode port = app.path("ports").path(0);
        assertThat(port.path("target").asInt()).isEqualTo(8080);
        assertThat(port.path("published").asText()).isEqualTo("8081");

        JsonNode env = app.path("environment");
        assertThat(env.path("SPRING_PROFILES_ACTIVE").asText()).isEqualTo("prod");
        assertThat(env.path("DB_URL").asText()).isEqualTo("jdbc:postgresql://db:5432/" + dbName);
        assertThat(env.path("DB_USER").asText()).isEqualTo(dbUser);
        assertThat(env.path("DB_PASSWORD").asText()).isEqualTo(dbPassword);
        assertThat(env.path("JWT_SECRET").asText()).as("секрет приходит из переменной окружения JWT_SECRET")
                .isEqualTo("compose-secret-compose-secret-compose-01");
        assertThat(Files.readString(compose)).as("секрет не записан в compose.yaml").doesNotContain("compose-secret");

        assertThat(app.path("depends_on").path("db").path("condition").asText())
                .as("приложение стартует, когда база готова").isEqualTo("service_healthy");
        assertThat(app.path("healthcheck").path("test").toString()).as("проверка здоровья приложения").contains("/actuator/health");
    }
}
