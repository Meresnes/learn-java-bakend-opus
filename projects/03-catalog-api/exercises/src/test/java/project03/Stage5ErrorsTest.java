package project03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 5. Этот файл менять не нужно. */
@DisplayName("Этап 5 · Ошибки и проверка данных")
class Stage5ErrorsTest extends CatalogTestBase {

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String product(String sku, long brandId, long categoryId) {
        return """
                {"sku": "%s", "name": "Test", "brandId": %d, "categoryId": %d, "priceCents": 100, "stock": 1}
                """.formatted(sku, brandId, categoryId);
    }

    @Test
    @DisplayName("5.1 · нет товара — 404 в формате ProblemDetail для GET, PUT и DELETE")
    void notFound() throws Exception {
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk());              // адрес существует (этап 4), а товара 99 нет
        mvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value(containsString("99")));
        mvc.perform(json(put("/api/products/99"), product("ZZ-0001", 1, 1)))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("5.2 · занятый артикул — 409 с артикулом в описании")
    void conflict() throws Exception {
        mvc.perform(json(post("/api/products"), product("AU-1001", 1, 3)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(containsString("AU-1001")));
        mvc.perform(json(put("/api/products/1"), product("AU-1001", 1, 3)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("5.3 · ошибки в полях — 400 и сообщение для каждого поля с ошибкой; ничего не сохраняется")
    void validation() throws Exception {
        mvc.perform(json(post("/api/products"), """
                        {"sku": "bad", "name": " ", "priceCents": -1, "stock": -5}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.sku").isString())
                .andExpect(jsonPath("$.errors.name").isString())
                .andExpect(jsonPath("$.errors.brandId").isString())
                .andExpect(jsonPath("$.errors.categoryId").isString())
                .andExpect(jsonPath("$.errors.priceCents").isString())
                .andExpect(jsonPath("$.errors.stock").isString())
                .andExpect(jsonPath("$.errors.description").doesNotExist());

        String longText = "x".repeat(2001);
        mvc.perform(json(post("/api/products"), """
                        {"sku": "ZZ-0001", "name": "Long", "description": "%s",
                         "brandId": 1, "categoryId": 1, "priceCents": 0, "stock": 0}
                        """.formatted(longText)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").isString())
                .andExpect(jsonPath("$.errors.sku").doesNotExist());
        mvc.perform(json(put("/api/products/1"), """
                        {"sku": "LT-1001", "name": "", "brandId": 1, "categoryId": 1, "priceCents": 1, "stock": 1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").isString());

        assertThat(count("products")).isEqualTo(12);
        assertThat(jdbc.queryForObject("SELECT name FROM products WHERE id = 1", String.class)).isEqualTo("Acme Book 14");
    }

    @Test
    @DisplayName("5.4 · ссылка на несуществующий бренд или категорию — 400 с её id в описании")
    void badReference() throws Exception {
        mvc.perform(json(post("/api/products"), product("ZZ-0001", 99, 1)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("99")));
        mvc.perform(json(post("/api/products"), product("ZZ-0001", 1, 77)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("77")));
        assertThat(count("products")).isEqualTo(12);
    }

    @Test
    @DisplayName("5.5 · неверная сортировка, id не числом, испорченный JSON — 400, а не 500")
    void badRequests() throws Exception {
        mvc.perform(get("/api/products").param("sort", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("password")));
        mvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest());
        mvc.perform(json(post("/api/products"), "{\"sku\": "))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
