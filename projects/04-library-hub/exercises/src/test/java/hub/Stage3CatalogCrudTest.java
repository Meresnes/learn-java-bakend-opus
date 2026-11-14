package hub;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 3. Этот файл менять не нужно. */
@DisplayName("Этап 3 · Авторы и книги: CRUD для администратора")
class Stage3CatalogCrudTest extends HubTestBase {

    private long createAuthor(String token, String name) throws Exception {
        return body(mvc.perform(as(token, withJson(post("/api/authors"), Map.of("name", name))))
                .andExpect(status().isCreated()).andReturn()).path("id").asLong();
    }

    private Map<String, Object> book(String isbn, String title, int year, int copies, List<Long> authorIds) {
        return Map.of("isbn", isbn, "title", title, "publishedYear", year, "totalCopies", copies, "authorIds", authorIds);
    }

    @Test
    @DisplayName("3.1 · авторы: создать, список по имени, изменить, удалить; повтор имени — 409, нет автора — 404")
    void authors() throws Exception {
        String admin = admin();
        mvc.perform(as(admin, withJson(post("/api/authors"), Map.of("name", "Robert Martin"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/authors/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Robert Martin"));
        long herbert = createAuthor(admin, "Frank Herbert");
        long typo = createAuthor(admin, "Jon Bloch");

        mvc.perform(as(admin, get("/api/authors")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(org.hamcrest.Matchers.contains("Frank Herbert", "Jon Bloch", "Robert Martin")));
        mvc.perform(as(admin, withJson(put("/api/authors/" + typo), Map.of("name", "Joshua Bloch"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Joshua Bloch"));
        mvc.perform(as(admin, withJson(post("/api/authors"), Map.of("name", "Frank Herbert"))))
                .andExpect(status().isConflict());
        mvc.perform(as(admin, withJson(put("/api/authors/" + herbert), Map.of("name", "Robert Martin"))))
                .andExpect(status().isConflict());
        mvc.perform(as(admin, withJson(post("/api/authors"), Map.of("name", " "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").isString());
        mvc.perform(as(admin, delete("/api/authors/" + typo))).andExpect(status().isNoContent());
        mvc.perform(as(admin, delete("/api/authors/" + typo)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        assertThat(count("authors")).isEqualTo(2);
    }

    @Test
    @DisplayName("3.2 · книги: создать с авторами, изменить, удалить; проверки полей, неизвестный автор, повтор ISBN")
    void books() throws Exception {
        String admin = admin();
        long herbert = createAuthor(admin, "Frank Herbert");
        long martin = createAuthor(admin, "Robert Martin");

        JsonNode created = body(mvc.perform(as(admin, withJson(post("/api/books"),
                        book("9780441013593", "Dune", 1965, 3, List.of(martin, herbert)))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/books/")))
                .andExpect(jsonPath("$.isbn").value("9780441013593"))
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.publishedYear").value(1965))
                .andExpect(jsonPath("$.totalCopies").value(3))
                .andExpect(jsonPath("$.availableCopies").value(3))
                .andExpect(jsonPath("$.authors[*].name").value(org.hamcrest.Matchers.contains("Frank Herbert", "Robert Martin")))
                .andReturn());
        long dune = created.path("id").asLong();

        mvc.perform(as(admin, withJson(post("/api/books"), book("9780441013593", "Copy", 1965, 1, List.of(herbert)))))
                .andExpect(status().isConflict());
        mvc.perform(as(admin, withJson(post("/api/books"), book("9780132350884", "Clean Code", 2008, 1, List.of(999L)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("999")));
        mvc.perform(as(admin, withJson(post("/api/books"), Map.of("isbn", "123", "title", "", "publishedYear", 3000,
                        "totalCopies", -1, "authorIds", List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.isbn").isString())
                .andExpect(jsonPath("$.errors.title").isString())
                .andExpect(jsonPath("$.errors.publishedYear").isString())
                .andExpect(jsonPath("$.errors.totalCopies").isString())
                .andExpect(jsonPath("$.errors.authorIds").isString());

        mvc.perform(as(admin, withJson(put("/api/books/" + dune), book("9780441013593", "Dune (Deluxe)", 2019, 5, List.of(herbert)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune (Deluxe)"))
                .andExpect(jsonPath("$.authors.length()").value(1));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM book_authors WHERE book_id = ?", Integer.class, dune)).isEqualTo(1);

        mvc.perform(as(admin, delete("/api/authors/" + herbert)))
                .andExpect(status().isConflict());
        mvc.perform(as(admin, delete("/api/books/" + dune))).andExpect(status().isNoContent());
        mvc.perform(as(admin, get("/api/books/" + dune))).andExpect(status().isNotFound());
        mvc.perform(as(admin, delete("/api/authors/" + herbert))).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("3.3 · читатель видит авторов, но не меняет ни авторов, ни книги (403); без входа — 401")
    void permissions() throws Exception {
        String admin = admin();
        long herbert = createAuthor(admin, "Frank Herbert");
        long dune = insertBook("9780441013593", "Dune", 1965, 2, herbert);
        String ann = reader("ann");

        mvc.perform(as(ann, get("/api/authors"))).andExpect(status().isOk());
        mvc.perform(as(ann, withJson(post("/api/authors"), Map.of("name", "Someone"))))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(as(ann, delete("/api/authors/" + herbert))).andExpect(status().isForbidden());
        mvc.perform(as(ann, withJson(post("/api/books"), book("9780132350884", "Clean Code", 2008, 1, List.of(herbert)))))
                .andExpect(status().isForbidden());
        mvc.perform(as(ann, withJson(put("/api/books/" + dune), book("9780441013593", "Hacked", 1965, 9, List.of(herbert)))))
                .andExpect(status().isForbidden());
        mvc.perform(as(ann, delete("/api/books/" + dune))).andExpect(status().isForbidden());
        mvc.perform(get("/api/authors")).andExpect(status().isUnauthorized());

        assertThat(count("authors")).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT title FROM books WHERE id = ?", String.class, dune)).isEqualTo("Dune");
    }
}
