package course.ch11;

import com.fasterxml.jackson.databind.ObjectMapper;
import course.ch11.account.AccountStore;
import course.ch11.account.DemoAccounts;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Общая основа тестов главы 11. Этот файл менять не нужно. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class SecurityTestBase {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected AccountStore accounts;

    @Autowired
    private DemoAccounts demoAccounts;

    @Autowired
    private ObjectMapper json;

    @BeforeEach
    void resetAccounts() {
        demoAccounts.reset();
    }

    /** Вход через POST /api/auth/login, возвращает токен. */
    protected String token(String username, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new LoginBody(username, password))))
                .andReturn();
        if (result.getResponse().getStatus() != 200) {
            throw new AssertionError("Вход " + username + " должен работать (урок 2, шаг 2), а ответ: "
                    + result.getResponse().getStatus() + " " + result.getResponse().getContentAsString());
        }
        return json.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    protected String annToken() throws Exception {
        return token("ann", "ann-password");
    }

    protected String adminToken() throws Exception {
        return token("admin", "admin-password");
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }

    private record LoginBody(String username, String password) {
    }
}
