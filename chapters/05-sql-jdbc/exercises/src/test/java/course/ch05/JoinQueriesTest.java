package course.ch05;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 2. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 2")
class JoinQueriesTest {

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("Шаг 1 · книги с авторами: название и имя автора")
    void step01_booksWithAuthors() {
        assertThat(TestDb.rows(JoinQueries.booksWithAuthors())).containsExactly(
                "Children of Dune | Frank Herbert",
                "Clean Architecture | Robert Martin",
                "Clean Code | Robert Martin",
                "Dune | Frank Herbert",
                "Effective Java | Joshua Bloch",
                "SPQR | Mary Beard",
                "Sapiens | Yuval Harari");
    }

    @Test
    @DisplayName("Шаг 2 · авторы и число книг, включая авторов без книг")
    void step02_authorsWithBookCount() {
        assertThat(TestDb.rows(JoinQueries.authorsWithBookCount()))
                .as("у Leo Tolstoy книг нет, но в результате он должен быть с нулём")
                .containsExactly(
                        "Frank Herbert | 2",
                        "Robert Martin | 2",
                        "Joshua Bloch | 1",
                        "Mary Beard | 1",
                        "Yuval Harari | 1",
                        "Leo Tolstoy | 0");
    }

    @Test
    @DisplayName("Шаг 3 · книги на руках: читатель, книга, дата выдачи")
    void step03_activeLoans() {
        assertThat(TestDb.rows(JoinQueries.activeLoans())).containsExactly(
                "Kate | Effective Java | 2026-02-01",
                "Kate | Dune | 2026-02-05",
                "Bob | Clean Code | 2026-02-20",
                "Bob | Children of Dune | 2026-02-25");
    }

    @Test
    @DisplayName("Шаг 4 · сводка по жанрам: жанр, число книг, минимальная и максимальная цена")
    void step04_genreStats() {
        assertThat(TestDb.rows(JoinQueries.genreStats())).containsExactly(
                "FICTION | 2 | 1500 | 1500",
                "HISTORY | 1 | 2800 | 2800",
                "PROGRAMMING | 3 | 3500 | 4200",
                "SCIENCE | 1 | 2500 | 2500");
    }

    @Test
    @DisplayName("Шаг 5 · книги, которые брали не меньше двух раз: название и число выдач")
    void step05_popularBooks() {
        assertThat(TestDb.rows(JoinQueries.popularBooks())).containsExactly("Dune | 3", "Clean Code | 2");
    }

    @Test
    @DisplayName("Шаг 6 ★ · книги, которые не брали ни разу")
    void step06_neverBorrowed() {
        assertThat(TestDb.rows(JoinQueries.neverBorrowed())).containsExactly("Clean Architecture", "SPQR");
    }
}
