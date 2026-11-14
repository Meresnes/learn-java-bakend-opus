package hub;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 4. Этот файл менять не нужно. */
@DisplayName("Этап 4 · Поиск книг")
class Stage4SearchTest extends HubTestBase {

    @Autowired
    private EntityManagerFactory emf;

    private String ann;
    private long herbert;
    private long martin;
    private long dune;
    private long cleanCode;

    @BeforeEach
    void books() throws Exception {
        herbert = insertAuthor("Frank Herbert");
        martin = insertAuthor("Robert Martin");
        long fowler = insertAuthor("Martin Fowler");
        long beck = insertAuthor("Kent Beck");
        dune = insertBook("9780441013593", "Dune", 1965, 2, herbert);
        insertBook("9780441172719", "Dune Messiah", 1969, 1, herbert);
        insertBook("9780593098233", "Children of Dune", 1976, 1, herbert);
        cleanCode = insertBook("9780132350884", "Clean Code", 2008, 1, martin);
        insertBook("9780134494166", "Clean Architecture", 2017, 3, martin);
        insertBook("9780134757599", "Refactoring", 2018, 2, fowler, beck);
        insertBook("9780321146533", "Test Driven Development", 2002, 1, beck);
        insertBook("9780321125217", "Domain-Driven Design", 2003, 0, fowler);
        insertBook("9780201633610", "Design Patterns", 1994, 1, martin, fowler);
        insertBook("9780137081073", "The Clean Coder", 2011, 1, martin);
        insertBook("9780201485677", "Refactoring (1st ed.)", 1999, 1, fowler, beck);
        insertBook("9780321127426", "Patterns of Enterprise Application Architecture", 2002, 2, fowler);
        ann = reader("ann");
        insertLoan("ann", cleanCode, TODAY.minusDays(3), TODAY.plusDays(11), null);
        insertLoan("admin", dune, TODAY.minusDays(3), TODAY.plusDays(11), null);
        insertLoan("admin", cleanCode, TODAY.minusDays(40), TODAY.minusDays(26), TODAY.minusDays(30));
    }

    @Test
    @DisplayName("4.1 · страница по умолчанию: 20 книг по названию, книга с авторами и свободными экземплярами")
    void defaultPage() throws Exception {
        mvc.perform(as(ann, get("/api/books")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(12))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Children of Dune"))
                .andExpect(jsonPath("$.items[1].title").value("Clean Architecture"))
                .andExpect(jsonPath("$.items[2].title").value("Clean Code"))
                .andExpect(jsonPath("$.items[2].totalCopies").value(1))
                .andExpect(jsonPath("$.items[2].availableCopies").value(0))
                .andExpect(jsonPath("$.items[2].authors[0].name").value("Robert Martin"));
        mvc.perform(get("/api/books")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("4.2 · фильтры: часть названия без учёта регистра, автор, наличие свободных экземпляров")
    void filters() throws Exception {
        mvc.perform(as(ann, get("/api/books").param("q", "DUNE")))
                .andExpect(jsonPath("$.items[*].title").value(contains("Children of Dune", "Dune", "Dune Messiah")));
        mvc.perform(as(ann, get("/api/books").param("authorId", String.valueOf(martin))))
                .andExpect(jsonPath("$.items[*].title").value(contains("Clean Architecture", "Clean Code", "Design Patterns", "The Clean Coder")));
        mvc.perform(as(ann, get("/api/books").param("q", "clean").param("authorId", String.valueOf(martin)).param("available", "true")))
                .andExpect(jsonPath("$.items[*].title").value(contains("Clean Architecture", "The Clean Coder")));
        mvc.perform(as(ann, get("/api/books").param("available", "false")))
                .andExpect(jsonPath("$.items[*].title").value(contains("Clean Code", "Domain-Driven Design")));
        mvc.perform(as(ann, get("/api/books").param("q", "dune").param("available", "true")))
                .andExpect(jsonPath("$.items[?(@.title == 'Dune')].availableCopies").value(contains(1)));
    }

    @Test
    @DisplayName("4.3 · страницы и сортировка: size, page, sort=publishedYear,desc; неизвестное поле сортировки — 400")
    void paging() throws Exception {
        mvc.perform(as(ann, get("/api/books").param("size", "5").param("page", "1")))
                .andExpect(jsonPath("$.items[*].title").value(contains(
                        "Dune", "Dune Messiah", "Patterns of Enterprise Application Architecture", "Refactoring", "Refactoring (1st ed.)")))
                .andExpect(jsonPath("$.totalPages").value(3));
        mvc.perform(as(ann, get("/api/books").param("size", "3").param("sort", "publishedYear,desc")))
                .andExpect(jsonPath("$.items[*].title").value(contains("Refactoring", "Clean Architecture", "The Clean Coder")));
        mvc.perform(as(ann, get("/api/books").param("sort", "isbn")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("isbn")));
    }

    @Test
    @DisplayName("4.4 · карточка книги: GET /api/books/{id}; нет книги — 404")
    void card() throws Exception {
        mvc.perform(as(ann, get("/api/books/" + dune)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dune))
                .andExpect(jsonPath("$.isbn").value("9780441013593"))
                .andExpect(jsonPath("$.availableCopies").value(1))
                .andExpect(jsonPath("$.authors[0].id").value(herbert));
        mvc.perform(as(ann, get("/api/books/99999"))).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("4.5 · страница из 10 книг с авторами и наличием — не больше 4 SQL-запросов (нет N+1)")
    void noNPlusOne() throws Exception {
        Statistics statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        mvc.perform(as(ann, get("/api/books").param("size", "10"))).andExpect(status().isOk());

        assertThat(statistics.getPrepareStatementCount())
                .as("запросов на страницу книг: страница, подсчёт, авторы и выдачи — без запроса на каждую книгу")
                .isLessThanOrEqualTo(4);
    }
}
