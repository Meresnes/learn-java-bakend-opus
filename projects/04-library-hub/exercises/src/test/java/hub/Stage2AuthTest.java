package hub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 2. Этот файл менять не нужно. */
@DisplayName("Этап 2 · Пользователи, вход, JWT")
class Stage2AuthTest extends HubTestBase {

    @Test
    @DisplayName("2.1 · администратор из настроек создаётся при старте и входит")
    void adminFromConfig() throws Exception {
        assertThat(jdbc.queryForObject("SELECT role FROM users WHERE username = 'admin'", String.class)).isEqualTo("ADMIN");
        assertThat(jdbc.queryForObject("SELECT password_hash FROM users WHERE username = 'admin'", String.class))
                .as("пароль хранится хешем BCrypt").startsWith("$2");

        mvc.perform(withJson(post("/api/auth/login"), Map.of("username", "admin", "password", "admin-password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.expiresIn").value(greaterThan(0)))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("2.2 · регистрация: 201 и роль USER; занятое имя — 409; ошибки полей — 400")
    void register() throws Exception {
        mvc.perform(withJson(post("/api/auth/register"), Map.of("username", "ann", "password", "ann-password")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("ann"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        String hash = jdbc.queryForObject("SELECT password_hash FROM users WHERE username = 'ann'", String.class);
        assertThat(new BCryptPasswordEncoder().matches("ann-password", hash)).isTrue();

        mvc.perform(withJson(post("/api/auth/register"), Map.of("username", "ann", "password", "other-password")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("ann")));
        mvc.perform(withJson(post("/api/auth/register"), Map.of("username", "A!", "password", "short")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").isString())
                .andExpect(jsonPath("$.errors.password").isString());
        mvc.perform(withJson(post("/api/auth/register"), Map.of("username", "boss", "password", "boss-password", "role", "ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @DisplayName("2.3 · вход и /api/auth/me; неверный пароль, нет токена или он испорчен — 401 ProblemDetail")
    void loginAndMe() throws Exception {
        String ann = reader("ann");
        mvc.perform(as(ann, get("/api/auth/me")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("ann"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.id").isNumber());
        mvc.perform(as(admin(), get("/api/auth/me")))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mvc.perform(withJson(post("/api/auth/login"), Map.of("username", "ann", "password", "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(as("not.a.token", get("/api/auth/me")))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
