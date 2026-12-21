package course.mdm;

import java.net.URI;
import java.net.http.*;
import java.util.*;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import static org.assertj.core.api.Assertions.*;

@DisplayName("Mini MDM · приёмочные проверки WAR")
class PlatformTest {
    static final org.testcontainers.containers.GenericContainer<?> os =
            new org.testcontainers.containers.GenericContainer<>("opensearchproject/opensearch:2.14.0")
                    .withEnv("discovery.type", "single-node")
                    .withEnv("DISABLE_INSTALL_DEMO_CONFIG", "true")
                    .withEnv("DISABLE_SECURITY_PLUGIN", "true")
                    .withEnv("OPENSEARCH_JAVA_OPTS", "-Xms512m -Xmx512m")
                    .withExposedPorts(9200)
                    .waitingFor(org.testcontainers.containers.wait.strategy.Wait.forHttp("/")
                            .withStartupTimeout(java.time.Duration.ofMinutes(2)));
    static final org.testcontainers.containers.PostgreSQLContainer<?> pg =
            new org.testcontainers.containers.PostgreSQLContainer<>("postgres:16-alpine");
    private static final org.testcontainers.containers.Network network =
            org.testcontainers.containers.Network.newNetwork();
    private static final org.testcontainers.containers.GenericContainer<?> api =
            new org.testcontainers.containers.GenericContainer<>("tomcat:9-jdk21-temurin")
                    .withNetwork(network)
                    .withCopyFileToContainer(org.testcontainers.utility.MountableFile.forHostPath(
                            System.getProperty("war")), "/usr/local/tomcat/webapps/ROOT.war")
                    .withEnv("DB_URL","jdbc:postgresql://db:5432/" + pg.getDatabaseName())
                    .withEnv("DB_USER",pg.getUsername())
                    .withEnv("DB_PASSWORD",pg.getPassword())
                    .withEnv("SEARCH_URL","http://search:9200")
                    .withExposedPorts(8080)
                    .waitingFor(org.testcontainers.containers.wait.strategy.Wait
                            .forLogMessage(".*Server startup in .*", 1)
                            .withStartupTimeout(java.time.Duration.ofMinutes(2)));
    private static JdbcTemplate db;
    private static String url;

    @BeforeAll
    static void deploy() {
        pg.withNetwork(network).withNetworkAliases("db").start();
        os.withNetwork(network).withNetworkAliases("search").start();
        db = new JdbcTemplate(new DriverManagerDataSource(pg.getJdbcUrl(),pg.getUsername(),pg.getPassword()));
        api.start();
        url = "http://" + api.getHost() + ":" + api.getMappedPort(8080) + "/api/products";
    }

    @AfterAll
    static void close() {
        api.stop();
        os.stop();
        pg.stop();
        network.close();
    }

    private static final ObjectMapper json = new ObjectMapper();
    private static final HttpClient client = HttpClient.newHttpClient();

    private JsonNode call(int status, String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(url + path)).timeout(java.time.Duration.ofSeconds(30));
        if (body != null) {
            request.header("Content-Type", path.equals("/import") ? "application/xml" : "application/json");
            request.POST(HttpRequest.BodyPublishers.ofString(body));
        }
        var result = client.send(request.build(),HttpResponse.BodyHandlers.ofString());
        String details = result.body();
        if (details.startsWith("<")) {
            details = details.replaceAll("(?s)<style[^>]*>.*?</style>", "")
                    .replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").strip();
        }
        assertThat(result.statusCode()).as("%s /products%s — %s", request.build().method(), path,
                details.substring(0, Math.min(240, details.length()))).isEqualTo(status);
        return json.readTree(result.body());
    }

    private String xml(String code, String name) {
        return "<catalog xmlns='urn:course:catalog:1'><product code='" + code + "'><name>"
                + name + "</name><stock>4</stock></product></catalog>";
    }

    private String card(String code, String name) throws Exception {
        return json.writeValueAsString(new Card(code,name,2));
    }

    private int count(String code) {
        return db.queryForObject("select count(*) from outbox where code=?",Integer.class,code);
    }

    @Test @DisplayName("Этап 1 · ручная запись и ошибка поля")
    void step01() throws Exception {
        assertThat(call(200,"",card("A"," Чай ")).path("name").asText()).as("Очисти название").isEqualTo("Чай");
        assertThat(call(400,"",card("A"," ")).path("field").asText()).isEqualTo("name");
        assertThat(count("A")).isEqualTo(1);
        assertThat(db.queryForObject("select name from product where code='A'",String.class)).isEqualTo("Чай");
    }

    @Test @DisplayName("Этап 2 · XSD отвергает некорректный файл")
    void step02() throws Exception {
        String bad = xml("B","Кофе").replace(">4<",">-1<");
        var error = call(400,"/import",bad);
        assertThat(error.path("field").asText()).as("Назови поле остатка").isEqualTo("stock");
        assertThat(error.path("message").asText()).isNotBlank();
        assertThat(count("B")).isZero();
        assertThat(call(400,"/import","<wrong/>").has("field")).isTrue();
    }

    @Test @DisplayName("Этап 3 · статус и повтор готового задания")
    void step03() throws Exception {
        String file = xml("C","Сок");
        var task = call(200,"/import",file);
        assertThat(task.path("status").asText()).as("Проверь завершение задания").isEqualTo("COMPLETED");
        assertThat(call(200,"/jobs/" + task.get("id"),null)).isEqualTo(task);
        assertThat(call(200,"/import",file)).isEqualTo(task);
        assertThat(count("C")).isEqualTo(1);
        assertThat(call(404,"/jobs/999999",null).path("field").asText()).isEqualTo("id");
    }

    @Test @DisplayName("Этап 3 · откат первого товара при ошибке второго")
    void step03rollback() throws Exception {
        String file = xml("D","Чай").replace("</catalog>",
                "<product code='E'><name> </name><stock>2</stock></product></catalog>");
        assertThat(call(400,"/import",file).path("field").asText()).as("Проверь имя").isEqualTo("name");
        assertThat(count("D")).isZero();
        assertThat(db.queryForObject("select count(*) from product where code='D'",Integer.class)).isZero();
        assertThat(db.queryForObject("select count(*) from batch_job_execution where status='FAILED'",
                Integer.class)).isPositive();
    }

    @Test @DisplayName("Этап 4 · чтение карточки из кеша")
    void step04() throws Exception {
        call(200,"",card("F","Fresh"));
        assertThat(call(200,"/F",null).path("name").asText()).as("Проверь первую загрузку").isEqualTo("Fresh");
        db.update("update product set name='Changed' where code='F'");
        assertThat(call(200,"/F",null).path("name").asText()).isEqualTo("Fresh");
        assertThat(call(404,"/missing",null).path("field").asText()).isEqualTo("code");
    }

    @Test @DisplayName("Этап 5 · JMS обновляет кеш, повтор безопасен")
    void step05() throws Exception {
        call(200,"",card("G","Old"));
        call(200,"/G",null);
        call(200,"",card("G","New"));
        assertThat(call(200,"/sync","").path("processed").asInt()).as("Доставь обе записи").isGreaterThanOrEqualTo(2);
        assertThat(call(200,"/G",null).path("name").asText()).isEqualTo("New");
        db.update("update outbox set sent=false where code='G'");
        assertThat(call(200,"/sync","").path("processed").asInt()).isEqualTo(2);
        assertThat(call(200,"/sync","").path("processed").asInt()).isZero();
        assertThat(call(200,"/G",null).path("name").asText()).isEqualTo("New");
    }

    @Test @DisplayName("Этап 6 · XML → Batch → поиск и ручное исправление")
    void step06() throws Exception {
        call(200,"/import",xml("H","Jasmine Tea"));
        call(200,"/sync","");
        var hits = call(200,"/search?q=JASMINE",null);
        assertThat(hits.size()).as("Одна индексная карточка на код").isEqualTo(1);
        assertThat(hits.at("/0/code").asText()).isEqualTo("H");
        call(200,"",card("H","Mint"));
        call(200,"/sync","");
        assertThat(call(200,"/search?q=jasmine",null).size()).isZero();
        assertThat(call(200,"/search?q=mint",null).at("/0/code").asText()).isEqualTo("H");
    }
}
