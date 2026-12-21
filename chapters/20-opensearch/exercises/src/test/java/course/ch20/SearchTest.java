package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;
import java.sql.Connection;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · Поиск и восстановление индекса")
class SearchTest {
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
    private static SearchHttp http;
    private Search search;
    private String index;
    private final Map<String, Object> tea = Map.of("code","A","name","Black Tea","category","hot","stock",3);
    private final Map<String, Object> green = Map.of("code","B","name","Green Tea","category","hot","stock",7);

    @BeforeAll static void start() {
        os.start();
        pg.start();
        http = new SearchHttp("http://" + os.getHost() + ":" + os.getMappedPort(9200));
    }
    @AfterAll static void stop() { pg.stop(); os.stop(); }
    @BeforeEach void init() {
        index = "goods-" + UUID.randomUUID();
        search = new Search(http, index);
    }

    @Test
    @DisplayName("Шаг 1 · Явный mapping")
    void step01() throws Exception {
        search.create();
        var fields = http.call("GET", index + "/_mapping", null).get(index).at("/mappings/properties");
        assertThat(fields.at("/code/type").asText()).as("Схема нужна до первой записи.").isEqualTo("keyword");
        assertThat(fields.at("/category/type").asText()).isEqualTo("keyword");
        assertThat(fields.at("/name/type").asText()).isEqualTo("text");
        assertThat(fields.at("/stock/type").asText()).isEqualTo("integer");
    }

    @Test
    @DisplayName("Шаг 2 · Пакетная запись")
    void step02() throws Exception {
        search.create();
        search.bulk(List.of(tea, green, tea));
        assertThat(http.call("GET", index + "/_count", null).path("count").asInt()).as("Проверь ошибки отдельных элементов даже при HTTP 200.").isEqualTo(2);
        assertThat(http.call("GET", index + "/_doc/A", null).at("/_source/name").asText()).isEqualTo("Black Tea");
        assertThatIllegalStateException().isThrownBy(() ->
                search.bulk(List.of(Map.of("code", "Z", "stock", "oops"))));
    }

    @Test
    @DisplayName("Шаг 3 · Поиск и страницы")
    void step03() throws Exception {
        search.create();
        search.bulk(List.of(tea, green, Map.of("code","X","category","cold","name","Tea","stock",9)));
        assertThat(search.find("TEA","hot",0,1)).as("Фильтр категории не должен менять регистр.").containsExactly("B");
        assertThat(search.find("tea","hot",1,2)).containsExactly("A");
        assertThat(search.find("green","hot",0,5)).containsExactly("B");
        assertThat(search.find("tea","HOT",0,5)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · Агрегации")
    void step04() throws Exception {
        search.create();
        search.bulk(List.of(tea,green,Map.of("code","C","category","cold")));
        assertThat(search.totals()).as("Число документов и число групп задаются отдельно.").containsExactlyInAnyOrderEntriesOf(Map.of("hot",2L,"cold",1L));
    }

    @Test
    @DisplayName("Шаг 5 · Восстановление из PostgreSQL")
    void step05() throws Exception {
        search.create();
        search.bulk(List.of(tea));
        try (var db = pg.createConnection(""); var st = db.createStatement()) {
            st.execute("create table product(code text,name text,category text,stock int)");
            st.execute("insert into product values ('A','Coffee','hot',3),('B','Tea','hot',7)");
            assertThat(search.find("tea","hot",0,10)).containsExactly("A");
            var fresh = new Search(http, index + "-v2");
            fresh.rebuild(db);
            assertThat(fresh.find("tea","hot",0,10)).as("Сравни имя товара в БД с документом того же кода.").containsExactly("B");
            assertThat(fresh.find("coffee","hot",0,10)).containsExactly("A");
            assertThat(db.isClosed()).isFalse();
        }
    }
}
