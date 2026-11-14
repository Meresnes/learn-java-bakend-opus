package course.ch07;

import course.ch07.errors.NotFoundException;
import course.ch07.members.MemberStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 3. Этот файл менять не нужно. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Урок 3")
class MemberApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MemberStore store;

    @BeforeEach
    void resetStore() {
        store.reset();
    }

    private org.springframework.test.web.servlet.ResultActions register(String json) throws Exception {
        return mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    @DisplayName("Шаг 1 · GET /api/members/{id} — без хеша пароля")
    void step01_get() throws Exception {
        mvc.perform(get("/api/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ann"))
                .andExpect(jsonPath("$.email").value("ann@mail.com"))
                .andExpect(jsonPath("$.registeredOn").value("2026-01-10"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("Шаг 2 · POST /api/members — регистрация")
    void step02_register() throws Exception {
        register("""
                {"name": "Bob", "email": "bob@mail.com", "password": "very-secret-1"}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/members/2"))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Bob"))
                .andExpect(jsonPath("$.registeredOn").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/api/members/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("bob@mail.com"));
    }

    @Test
    @DisplayName("Шаг 3 · неправильные данные регистрации — 400")
    void step03_validation() throws Exception {
        register("""
                {"name": "  ", "email": "bob@mail.com", "password": "very-secret-1"}
                """).andExpect(status().isBadRequest());
        register("""
                {"name": "Bob", "email": "not-an-email", "password": "very-secret-1"}
                """).andExpect(status().isBadRequest());
        register("""
                {"name": "Bob", "email": "", "password": "very-secret-1"}
                """).andExpect(status().isBadRequest());
        register("""
                {"name": "Bob", "email": "bob@mail.com", "password": "short"}
                """).andExpect(status().isBadRequest());
        register("""
                {"name": "Bob", "email": "bob@mail.com"}
                """).andExpect(status().isBadRequest());
        register("{\"name\": \"" + "x".repeat(101) + "\", \"email\": \"bob@mail.com\", \"password\": \"very-secret-1\"}")
                .andExpect(status().isBadRequest());
        assertThatThrownBy(() -> store.getById(2))
                .as("ни один неправильный запрос не должен был создать читателя")
                .isInstanceOf(NotFoundException.class);
    }
}
