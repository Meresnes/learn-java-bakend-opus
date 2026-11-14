package course.ch11;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 3. Этот файл менять не нужно. */
@DisplayName("Урок 3")
class AuthorizationTest extends SecurityTestBase {

    @Test
    @DisplayName("Шаг 1 · /api/admin/** только для ADMIN: USER получает 403, аноним — 401")
    void step01_urlRoles() throws Exception {
        mvc.perform(get("/api/admin/stats").header("Authorization", bearer(adminToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accounts").value(2));
        mvc.perform(get("/api/admin/stats").header("Authorization", bearer(annToken())))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me").header("Authorization", bearer(annToken())))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Шаг 2 · права на методах сервисов: удаляет книги ADMIN; выдачи видит владелец или ADMIN")
    void step02_methodSecurity() throws Exception {
        String ann = annToken();
        String admin = adminToken();

        mvc.perform(delete("/api/books/7").header("Authorization", bearer(ann)))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/books/7").header("Authorization", bearer(admin)))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/users/ann/loans").header("Authorization", bearer(ann)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/admin/loans").header("Authorization", bearer(ann)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users/ann/loans").header("Authorization", bearer(admin)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Шаг 3 · CORS: фронтенд с http://localhost:5173 может вызывать API, другие сайты — нет")
    void step03_cors() throws Exception {
        mvc.perform(options("/api/me")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(options("/api/books/7")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "DELETE"))
                .andExpect(status().isOk());
        mvc.perform(options("/api/me")
                        .header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/me").header("Origin", "http://localhost:5173").header("Authorization", bearer(annToken())))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
