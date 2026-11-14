package course.ch07;

import course.ch07.members.MemberStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 4. Этот файл менять не нужно. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Урок 4")
class ErrorHandlingTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MemberStore store;

    @BeforeEach
    void resetStore() {
        store.reset();
    }

    @Test
    @DisplayName("Шаг 1 · нет читателя — 404 в формате ProblemDetail")
    void step01_notFound() throws Exception {
        mvc.perform(get("/api/members/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Member 99 not found"));
    }

    @Test
    @DisplayName("Шаг 2 · e-mail уже занят — 409")
    void step02_conflict() throws Exception {
        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Another Ann", "email": "ANN@mail.com", "password": "very-secret-1"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(containsString("ANN@mail.com")));
    }

    @Test
    @DisplayName("Шаг 3 · ошибки проверки — 400 и список полей с ошибками")
    void step03_validationErrors() throws Exception {
        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "", "email": "not-an-email", "password": "short"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").isString())
                .andExpect(jsonPath("$.errors.email").isString())
                .andExpect(jsonPath("$.errors.password").isString());
        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "Bob", "email": "bob@mail.com", "password": "short"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").isString())
                .andExpect(jsonPath("$.errors.name").doesNotExist())
                .andExpect(jsonPath("$.errors.email").doesNotExist());
    }

    @Test
    @DisplayName("Шаг 4 · неожиданная ошибка — 500 без подробностей")
    void step04_unexpected() throws Exception {
        mvc.perform(get("/api/debug/fail"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(content().string(not(containsString("hunter2"))))
                .andExpect(content().string(not(containsString("db://"))));
    }
}
