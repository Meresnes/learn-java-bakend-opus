package course.ch07;

import course.ch07.books.BookStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверки урока 2. Этот файл менять не нужно. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Урок 2")
class BookControllerTest {

    private static final String NEW_BOOK = """
            {"isbn": "9781492078005", "title": "Learning SQL", "author": "Alan Beaulieu", "year": 2020, "priceCents": 4550}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookStore store;

    @BeforeEach
    void resetStore() {
        store.reset();
    }

    @Test
    @DisplayName("Шаг 1 · GET /api/books — все книги")
    void step01_list() throws Exception {
        mvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[2].priceCents").value(1500));
    }

    @Test
    @DisplayName("Шаг 2 · GET /api/books?author=... — фильтр по автору")
    void step02_filter() throws Exception {
        mvc.perform(get("/api/books").param("author", "martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].title").value("Clean Architecture"));
        mvc.perform(get("/api/books").param("author", "tolstoy"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Шаг 3 · GET /api/books/{id} — книга или 404")
    void step03_get() throws Exception {
        mvc.perform(get("/api/books/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.author").value("Frank Herbert"));
        mvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/books/3").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>Dune</title>")));
    }

    @Test
    @DisplayName("Шаг 4 · POST /api/books — 201, заголовок Location и созданная книга")
    void step04_create() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(NEW_BOOK))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/books/5"))
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Learning SQL"));
        mvc.perform(get("/api/books/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priceCents").value(4550));
    }

    @Test
    @DisplayName("Шаг 5 · PUT и DELETE /api/books/{id}")
    void step05_updateDelete() throws Exception {
        mvc.perform(put("/api/books/1").contentType(MediaType.APPLICATION_JSON).content(NEW_BOOK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learning SQL"));
        mvc.perform(put("/api/books/99").contentType(MediaType.APPLICATION_JSON).content(NEW_BOOK))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/books/2")).andExpect(status().isNoContent());
        mvc.perform(get("/api/books/2")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/books/2")).andExpect(status().isNotFound());
    }
}
