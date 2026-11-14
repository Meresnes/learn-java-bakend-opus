package course.ch13;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 1 (бэкенд). Этот файл менять не нужно. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Урок 1")
class ApiContractTest {

    private static final String FRONTEND = "http://localhost:5173";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String token(String username, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    private static List<String> texts(JsonNode array) {
        List<String> result = new ArrayList<>();
        array.forEach(node -> result.add(node.asText()));
        return result;
    }

    @Test
    @DisplayName("Шаг 1 · OpenAPI: имена операций, обязательные поля, ответ 404, схема Bearer JWT")
    void step01_openApi() throws Exception {
        JsonNode api = json.readTree(mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        JsonNode paths = api.path("paths");

        assertThat(paths.path("/api/books").path("get").path("operationId").asText()).isEqualTo("listBooks");
        assertThat(paths.path("/api/books").path("post").path("operationId").asText()).isEqualTo("createBook");
        assertThat(paths.path("/api/books/{id}").path("get").path("operationId").asText()).isEqualTo("getBook");
        assertThat(paths.path("/api/auth/login").path("post").path("operationId").asText()).isEqualTo("login");

        JsonNode schemas = api.path("components").path("schemas");
        assertThat(texts(schemas.path("BookResponse").path("required")))
                .as("все поля BookResponse обязательны: в TypeScript они не должны стать необязательными")
                .containsExactlyInAnyOrder("id", "title", "author", "year", "available");
        assertThat(texts(schemas.path("PageResponseBookResponse").path("required")))
                .as("все поля страницы обязательны")
                .containsExactlyInAnyOrder("items", "page", "size", "totalElements", "totalPages");
        assertThat(texts(schemas.path("CreateBookRequest").path("required")))
                .containsExactlyInAnyOrder("title", "author", "year");

        JsonNode notFound = paths.path("/api/books/{id}").path("get").path("responses").path("404");
        assertThat(notFound.isMissingNode()).as("у getBook описан ответ 404").isFalse();
        assertThat(notFound.path("content").path("application/problem+json").path("schema").path("$ref").asText())
                .as("ответ 404 — ProblemDetail в application/problem+json").endsWith("/ProblemDetail");

        JsonNode bearer = api.path("components").path("securitySchemes").path("bearerAuth");
        assertThat(bearer.path("type").asText()).isEqualTo("http");
        assertThat(bearer.path("scheme").asText()).isEqualTo("bearer");
        assertThat(bearer.path("bearerFormat").asText()).isEqualTo("JWT");
        assertThat(api.path("security").toString()).as("токен нужен по умолчанию для всех операций").contains("bearerAuth");
        JsonNode loginSecurity = paths.path("/api/auth/login").path("post").path("security");
        assertThat(loginSecurity.isArray() && loginSecurity.isEmpty()).as("для входа токен не нужен: security = []").isTrue();
    }

    @Test
    @DisplayName("Шаг 2 · 401 и 403 приходят в формате ProblemDetail, как остальные ошибки")
    void step02_securityErrors() throws Exception {
        mvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").isNotEmpty());
        mvc.perform(get("/api/books").header("Authorization", "Bearer broken.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));

        mvc.perform(post("/api/books").header("Authorization", token("ann", "ann-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New\",\"author\":\"Me\",\"year\":2026}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));

        mvc.perform(get("/api/books/999").header("Authorization", token("ann", "ann-password")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/api/books").param("size", "2").header("Authorization", token("ann", "ann-password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(20));
    }

    @Test
    @DisplayName("Шаг 3 · CORS для фронтенда: заголовок Location виден скрипту, проверка CORS кешируется на час")
    void step03_cors() throws Exception {
        mvc.perform(options("/api/books")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
        mvc.perform(options("/api/books")
                        .header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/books").header("Origin", FRONTEND)
                        .header("Authorization", token("admin", "admin-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Fresh Book\",\"author\":\"Admin\",\"year\":2026}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
                .andExpect(header().string("Access-Control-Expose-Headers", containsString("Location")))
                .andExpect(header().string("Location", not(containsString("http"))));
    }
}
