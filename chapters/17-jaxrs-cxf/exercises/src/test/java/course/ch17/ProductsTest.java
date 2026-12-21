package course.ch17;

import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import javax.ws.rs.container.*;
import javax.ws.rs.ext.ExceptionMapper;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · От URL до ответа в Tomcat")
class ProductsTest {
    private static org.apache.catalina.startup.Tomcat server;
    private static String url;

    @BeforeAll
    static void deploy(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        server = new org.apache.catalina.startup.Tomcat();
        server.setBaseDir(dir.toString());
        java.nio.file.Files.createDirectories(dir.resolve("webapps"));
        server.setAddDefaultWebXmlToWebapp(false);
        server.setPort(0);
        server.getConnector().setProperty("address", "127.0.0.1");
        var app = server.addWebapp("", System.getProperty("war"));
        app.setReloadable(false);
        server.start();
        url = "http://127.0.0.1:" + server.getConnector().getLocalPort() + "/api/products";
    }

    @AfterAll
    static void close() throws Exception {
        server.stop();
        server.destroy();
    }

    private HttpResponse<String> send(String path, String json) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(url + path)).header("X-Trace", "r7");
        if (json != null) request.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    @DisplayName("Шаг 1 · Идентификатор запроса")
    void step01() throws Exception {
        assertThat(Products.trace(null)).as("Заголовок может отсутствовать.").isEqualTo("local");
        assertThat(Products.trace("  ")).isEqualTo("local");
        assertThat(Products.trace(" abc ")).isEqualTo("abc");
    }

    @Test
    @DisplayName("Шаг 2 · Параметры GET")
    void step02() throws Exception {
        var res = send("/A?copies=2", null);
        assertThat(res.statusCode()).as("Сравни имена параметров с шаблоном пути.").isEqualTo(200);
        assertThat(res.body()).contains("\"code\":\"A\"", "\"copies\":2");
        assertThat(res.headers().firstValue("X-Trace")).contains("r7");
        assertThat(send("/B", null).body()).contains("\"copies\":1");
    }

    @Test
    @DisplayName("Шаг 3 · Входная модель и конвертер")
    void step03() throws Exception {
        var in = new Products.Input();
        in.code = " X ";
        in.name = " Milk ";
        var item = Products.convert(in);
        assertThat(item.name).as("Проверяй поля в порядке code, name.").isEqualTo("Milk");
        assertThat(item.code).isEqualTo("X");
        assertThat(in.code).isEqualTo(" X ");
        in.name = " ";
        assertThatThrownBy(() -> Products.convert(in)).isInstanceOf(Products.Invalid.class).hasMessage("name");
    }

    @Test
    @DisplayName("Шаг 4 · Ответ POST")
    void step04() throws Exception {
        var r = send("", "{\"code\":\" Q \",\"name\":\" Tea \"}");
        assertThat(r.statusCode()).as("HTTP-статус и тело задаются отдельно.").isEqualTo(201);
        assertThat(r.body()).contains("\"code\":\"Q\"", "\"name\":\"Tea\"");
        assertThat(r.headers().firstValue("Content-Type").orElse("")).startsWith("application/json");
    }

    @Test
    @DisplayName("Шаг 5 · Ошибки полей")
    void step05() throws Exception {
        for (String path : new String[]{"/A?copies=0", ""}) {
            var r = send(path, path.isEmpty() ? "{}" : null);
            assertThat(r.statusCode()).as("Имя поля уже хранится в исключении.").isEqualTo(400);
            assertThat(r.body()).contains("\"field\":\"" + (path.isEmpty() ? "code" : "copies") + "\"");
        }
    }
}
