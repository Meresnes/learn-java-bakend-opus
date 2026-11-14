package hub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Приёмочные тесты этапа 8. Этот файл менять не нужно.
 *
 * Проверяют файлы сборки и запуска, не собирая образы: настоящий запуск — docker compose up (см. MILESTONES.md).
 */
@DisplayName("Этап 8 · Фронтенд и запуск одной командой")
class Stage8DeliveryTest {

    private static final Path MODULE = Path.of(System.getProperty("hub.moduleDir", "."));
    private static final Path ROOT = MODULE.resolve(System.getProperty("hub.srcRoot", "exercises"));

    private static List<String> instructions(Path dockerfile) throws Exception {
        assertThat(dockerfile).as("нет файла " + MODULE.relativize(dockerfile)).exists();
        return Files.readAllLines(dockerfile).stream().map(String::strip)
                .filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
    }

    private static List<String> froms(List<String> lines) {
        return lines.stream().filter(l -> l.toUpperCase().startsWith("FROM ")).map(String::toLowerCase).toList();
    }

    @Test
    @DisplayName("8.1 · образ бэкенда: многоступенчатый, на JRE, не от root, порт 8080")
    void backendImage() throws Exception {
        List<String> lines = instructions(ROOT.resolve("Dockerfile"));
        List<String> froms = froms(lines);
        assertThat(froms).as("стадии сборки").hasSizeGreaterThanOrEqualTo(2);
        assertThat(froms.get(froms.size() - 1)).as("итоговый образ на JRE").contains("jre");
        assertThat(lines).as("порт 8080").anyMatch(l -> l.toUpperCase().matches("EXPOSE\\s+8080.*"));
        assertThat(lines).as("приложение работает не от root")
                .anyMatch(l -> l.toUpperCase().startsWith("USER ") && !l.toLowerCase().matches("user\\s+(root|0)\\s*"));
    }

    @Test
    @DisplayName("8.2 · фронтенд: React-проект собирается в Node и раздаётся nginx, который пересылает /api бэкенду")
    void frontend() throws Exception {
        Path frontend = ROOT.resolve("frontend");
        JsonNode pkg = new ObjectMapper().readTree(frontend.resolve("package.json").toFile());
        assertThat(pkg.path("scripts").path("build").asText()).as("скрипт сборки в package.json").isNotBlank();
        assertThat(pkg.path("dependencies").has("react")).as("фронтенд на React").isTrue();

        List<String> froms = froms(instructions(frontend.resolve("Dockerfile")));
        assertThat(froms).hasSizeGreaterThanOrEqualTo(2);
        assertThat(froms.get(0)).as("первая стадия собирает фронтенд в Node").contains("node");
        assertThat(froms.get(froms.size() - 1)).as("итоговый образ — nginx").contains("nginx");

        Path nginx = frontend.resolve("nginx.conf");
        assertThat(nginx).as("нет файла frontend/nginx.conf").exists();
        String conf = Files.readString(nginx);
        assertThat(conf).as("запросы /api уходят на сервис backend").contains("location /api").contains("http://backend:8080");
        assertThat(conf).as("любой путь SPA отдаёт index.html").contains("try_files").contains("/index.html");
    }

    @Test
    @DisplayName("8.3 · compose.yaml: база, бэкенд и фронтенд; секреты из окружения; наружу открыт только фронтенд на 8080")
    void compose() throws Exception {
        Path compose = ROOT.resolve("compose.yaml");
        assertThat(compose).as("нет файла compose.yaml").exists();
        ProcessBuilder builder = new ProcessBuilder("docker", "compose", "-f", compose.toString(), "config", "--format", "json")
                .directory(MODULE.toFile()).redirectErrorStream(true);
        builder.environment().putAll(Map.of(
                "JWT_SECRET", "dGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQ=",
                "ADMIN_PASSWORD", "test-admin-password"));
        Process process = builder.start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        process.waitFor(2, TimeUnit.MINUTES);
        assertThat(process.exitValue()).as("docker compose config:\n" + output).isZero();
        JsonNode services = new ObjectMapper().readTree(output.substring(output.indexOf('{'))).path("services");

        JsonNode db = services.path("db");
        assertThat(db.path("image").asText()).as("сервис db").startsWith("postgres:16");
        assertThat(db.path("healthcheck").path("test").toString()).contains("pg_isready");
        assertThat(db.path("volumes").toString()).contains("/var/lib/postgresql/data").contains("\"type\":\"volume\"");
        assertThat(db.has("ports")).as("база наружу не открыта").isFalse();
        String dbName = db.path("environment").path("POSTGRES_DB").asText();

        JsonNode backend = services.path("backend");
        assertThat(backend.path("build").path("dockerfile").asText()).as("сервис backend собирается своим Dockerfile").endsWith("Dockerfile");
        assertThat(Path.of(backend.path("build").path("context").asText()).toRealPath())
                .as("контекст сборки бэкенда — папка проекта, где лежит build/libs/app.jar").isEqualTo(MODULE.toRealPath());
        JsonNode env = backend.path("environment");
        assertThat(env.path("DB_URL").asText()).isEqualTo("jdbc:postgresql://db:5432/" + dbName);
        assertThat(env.path("DB_USER").asText()).isEqualTo(db.path("environment").path("POSTGRES_USER").asText());
        assertThat(env.path("DB_PASSWORD").asText()).isEqualTo(db.path("environment").path("POSTGRES_PASSWORD").asText());
        assertThat(env.path("JWT_SECRET").asText()).as("секрет JWT из окружения").isEqualTo("dGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQ=");
        assertThat(env.path("ADMIN_PASSWORD").asText()).as("пароль администратора из окружения").isEqualTo("test-admin-password");
        assertThat(Files.readString(compose)).doesNotContain("test-admin-password");
        assertThat(backend.path("depends_on").path("db").path("condition").asText()).isEqualTo("service_healthy");
        assertThat(backend.path("healthcheck").path("test").toString()).contains("/actuator/health");
        assertThat(backend.has("ports")).as("бэкенд доступен только через фронтенд").isFalse();

        JsonNode frontend = services.path("frontend");
        assertThat(Path.of(frontend.path("build").path("context").asText()).toRealPath())
                .isEqualTo(ROOT.resolve("frontend").toRealPath());
        assertThat(frontend.path("ports").path(0).path("target").asInt()).isEqualTo(80);
        assertThat(frontend.path("ports").path(0).path("published").asText()).isEqualTo("8080");
        assertThat(frontend.path("depends_on").has("backend")).isTrue();
    }
}
