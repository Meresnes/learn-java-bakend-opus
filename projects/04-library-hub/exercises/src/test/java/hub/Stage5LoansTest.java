package hub;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 5. Этот файл менять не нужно. Сегодня по часам приложения — 1 марта 2026. */
@DisplayName("Этап 5 · Выдачи")
class Stage5LoansTest extends HubTestBase {

    private String ann;
    private String bob;
    private long herbert;
    private long dune;
    private long messiah;
    private long children;
    private long cleanCode;

    @BeforeEach
    void data() throws Exception {
        herbert = insertAuthor("Frank Herbert");
        dune = insertBook("9780441013593", "Dune", 1965, 2, herbert);
        messiah = insertBook("9780441172719", "Dune Messiah", 1969, 1, herbert);
        children = insertBook("9780593098233", "Children of Dune", 1976, 1, herbert);
        cleanCode = insertBook("9780132350884", "Clean Code", 2008, 1, herbert);
        ann = reader("ann");
        bob = reader("bob");
    }

    private JsonNode borrow(String token, long bookId) throws Exception {
        return body(mvc.perform(as(token, withJson(post("/api/loans"), Map.of("bookId", bookId))))
                .andExpect(status().isCreated()).andReturn());
    }

    @Test
    @DisplayName("5.1 · взять книгу: 201, срок 14 дней, свободных экземпляров становится меньше")
    void borrowBook() throws Exception {
        mvc.perform(as(ann, withJson(post("/api/loans"), Map.of("bookId", dune))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.bookId").value(dune))
                .andExpect(jsonPath("$.bookTitle").value("Dune"))
                .andExpect(jsonPath("$.username").value("ann"))
                .andExpect(jsonPath("$.borrowedOn").value("2026-03-01"))
                .andExpect(jsonPath("$.dueOn").value("2026-03-15"))
                .andExpect(jsonPath("$.returnedOn").doesNotExist())
                .andExpect(jsonPath("$.overdue").value(false));
        mvc.perform(as(ann, get("/api/books/" + dune))).andExpect(jsonPath("$.availableCopies").value(1));
        assertThat(jdbc.queryForObject("SELECT due_on FROM loans", java.sql.Date.class).toLocalDate())
                .isEqualTo(TODAY.plusDays(14));
    }

    @Test
    @DisplayName("5.2 · правила: нет свободных — 409; та же книга дважды — 409; больше 3 книг — 409; нет книги — 404")
    void rules() throws Exception {
        borrow(ann, messiah);
        mvc.perform(as(bob, withJson(post("/api/loans"), Map.of("bookId", messiah))))
                .andExpect(status().isConflict());
        borrow(bob, dune);
        mvc.perform(as(bob, withJson(post("/api/loans"), Map.of("bookId", dune))))
                .andExpect(status().isConflict());

        borrow(ann, dune);
        borrow(ann, children);
        mvc.perform(as(ann, withJson(post("/api/loans"), Map.of("bookId", cleanCode))))
                .andExpect(status().isConflict());

        mvc.perform(as(bob, withJson(post("/api/loans"), Map.of("bookId", 99999))))
                .andExpect(status().isNotFound());
        mvc.perform(as(bob, withJson(post("/api/loans"), "{}")))
                .andExpect(status().isBadRequest());
        mvc.perform(withJson(post("/api/loans"), Map.of("bookId", dune)))
                .andExpect(status().isUnauthorized());
        assertThat(count("loans")).isEqualTo(4);
    }

    @Test
    @DisplayName("5.3 · вернуть книгу: свою — 200; повторно — 409; чужую — 403; администратор может вернуть любую")
    void returnBook() throws Exception {
        long annLoan = borrow(ann, dune).path("id").asLong();
        long bobLoan = borrow(bob, messiah).path("id").asLong();
        clock.set(TODAY.plusDays(5));

        mvc.perform(as(bob, post("/api/loans/" + annLoan + "/return")))
                .andExpect(status().isForbidden());
        mvc.perform(as(ann, post("/api/loans/" + annLoan + "/return")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn").value("2026-03-06"))
                .andExpect(jsonPath("$.overdue").value(false));
        mvc.perform(as(ann, post("/api/loans/" + annLoan + "/return")))
                .andExpect(status().isConflict());
        mvc.perform(as(admin(), post("/api/loans/" + bobLoan + "/return")))
                .andExpect(status().isOk());
        mvc.perform(as(ann, post("/api/loans/99999/return")))
                .andExpect(status().isNotFound());
        mvc.perform(as(ann, get("/api/books/" + messiah))).andExpect(jsonPath("$.availableCopies").value(1));
    }

    @Test
    @DisplayName("5.4 · мои выдачи: только свои, новые сверху; просроченные помечены")
    void myLoans() throws Exception {
        borrow(ann, dune);
        clock.set(TODAY.plusDays(2));
        borrow(ann, messiah);
        borrow(bob, children);
        clock.set(TODAY.plusDays(15));

        mvc.perform(as(ann, get("/api/loans/my")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].bookTitle").value(contains("Dune Messiah", "Dune")))
                .andExpect(jsonPath("$[*].overdue").value(contains(false, true)));
        mvc.perform(as(bob, get("/api/loans/my")))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("5.5 · книгу с выдачами нельзя удалить; экземпляров нельзя сделать меньше, чем на руках")
    void bookIntegrity() throws Exception {
        borrow(ann, dune);
        borrow(bob, dune);
        String admin = admin();
        mvc.perform(as(admin, delete("/api/books/" + dune))).andExpect(status().isConflict());
        mvc.perform(as(admin, withJson(put("/api/books/" + dune), Map.of("isbn", "9780441013593", "title", "Dune",
                        "publishedYear", 1965, "totalCopies", 1, "authorIds", List.of(herbert)))))
                .andExpect(status().isConflict());
        mvc.perform(as(admin, withJson(put("/api/books/" + dune), Map.of("isbn", "9780441013593", "title", "Dune",
                        "publishedYear", 1965, "totalCopies", 3, "authorIds", List.of(herbert)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(1));
    }
}
