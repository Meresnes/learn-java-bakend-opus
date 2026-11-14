package course.ch07;

import course.ch07.books.BookStore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверки урока 1. Этот файл менять не нужно.
 * Тест поднимает приложение целиком и отправляет в него HTTP-запросы через MockMvc (без настоящего сервера).
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Урок 1")
class SpringBootBasicsTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("Шаг 1 · приложение стартует и находит бины своего пакета")
    void step01_contextLoads() {
        assertThat(context.getBean(BookStore.class)).isNotNull();
    }

    @Test
    @DisplayName("Шаг 2 · GET /api/hello")
    void step02_hello() throws Exception {
        mvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Library!"));
    }

    @Test
    @DisplayName("Шаг 3 · GET /api/hello/{name} и параметр lang")
    void step03_helloName() throws Exception {
        mvc.perform(get("/api/hello/Ann"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Ann!"));
        mvc.perform(get("/api/hello/Ann").param("lang", "ru"))
                .andExpect(content().string("Привет, Ann!"));
        mvc.perform(get("/api/hello/Bob").param("lang", "en"))
                .andExpect(content().string("Hello, Bob!"));
    }

    @Test
    @DisplayName("Шаг 4 · GET /api/info возвращает настройки из application.yml")
    void step04_info() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("City Library"))
                .andExpect(jsonPath("$.loanDays").value(21))
                .andExpect(jsonPath("$.maxBooks").value(3));
    }
}
