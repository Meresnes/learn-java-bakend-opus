package hub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 7. Этот файл менять не нужно. Сегодня по часам приложения — 1 марта 2026. */
@DisplayName("Этап 7 · Отчёты")
class Stage7ReportsTest extends HubTestBase {

    private String admin;
    private String ann;
    private long dune;
    private long cleanCode;
    private long refactoring;

    @BeforeEach
    void data() throws Exception {
        long author = insertAuthor("Various");
        dune = insertBook("9780441013593", "Dune", 1965, 5, author);
        cleanCode = insertBook("9780132350884", "Clean Code", 2008, 5, author);
        refactoring = insertBook("9780134757599", "Refactoring", 2018, 5, author);
        insertBook("9780321125217", "Domain-Driven Design", 2003, 5, author);
        admin = admin();
        ann = reader("ann");
        reader("bob");
        reader("cid");

        // Dune — 3 выдачи, Clean Code — 3, Refactoring — 1, DDD — ни одной
        insertLoan("ann", dune, TODAY.minusDays(60), TODAY.minusDays(46), TODAY.minusDays(50));
        insertLoan("bob", dune, TODAY.minusDays(20), TODAY.minusDays(6), null);            // просрочка 6 дней
        insertLoan("cid", dune, TODAY.minusDays(10), TODAY.plusDays(4), null);
        insertLoan("ann", cleanCode, TODAY.minusDays(30), TODAY.minusDays(16), null);      // просрочка 16 дней
        insertLoan("bob", cleanCode, TODAY.minusDays(40), TODAY.minusDays(26), TODAY.minusDays(30));
        insertLoan("cid", cleanCode, TODAY.minusDays(14), TODAY, null);                    // срок сегодня — ещё не просрочка
        insertLoan("ann", refactoring, TODAY.minusDays(25), TODAY.minusDays(11), TODAY.minusDays(1)); // вернула с опозданием
    }

    @Test
    @DisplayName("7.1 · топ книг по числу выдач: по убыванию, при равенстве — по названию; limit")
    void topBooks() throws Exception {
        mvc.perform(as(admin, get("/api/reports/top-books")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title").value(contains("Clean Code", "Dune", "Refactoring")))
                .andExpect(jsonPath("$[*].loans").value(contains(3, 3, 1)))
                .andExpect(jsonPath("$[0].bookId").value(cleanCode));
        mvc.perform(as(admin, get("/api/reports/top-books").param("limit", "1")))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(as(ann, get("/api/reports/top-books")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("7.2 · просрочки: только невозвращённые с прошедшим сроком, самые долгие сверху")
    void overdue() throws Exception {
        mvc.perform(as(admin, get("/api/reports/overdue")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username").value(contains("ann", "bob")))
                .andExpect(jsonPath("$[*].bookTitle").value(contains("Clean Code", "Dune")))
                .andExpect(jsonPath("$[*].daysOverdue").value(contains(16, 6)))
                .andExpect(jsonPath("$[0].dueOn").value("2026-02-13"))
                .andExpect(jsonPath("$[0].loanId").isNumber());

        clock.set(TODAY.plusDays(10));
        mvc.perform(as(admin, get("/api/reports/overdue")))
                .andExpect(jsonPath("$[*].daysOverdue").value(contains(26, 16, 10, 6)));
        mvc.perform(as(ann, get("/api/reports/overdue")))
                .andExpect(status().isForbidden());
    }
}
