package project01;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

/** Приёмочные тесты этапа 3. Этот файл менять не нужно. */
@DisplayName("Этап 3 · Reports: книги и жанры")
class Stage3ReportsTest {

    private final Reports reports = new Reports(TestData.library());

    @Test
    @DisplayName("3.1 · выдача несуществующей книги или читателю, которого нет, — DataException")
    void rejectsInconsistentData() {
        Loan unknownBook = new Loan("b99", "m1", LocalDate.of(2026, 1, 1), null);
        assertThatThrownBy(() -> new Reports(new Library(TestData.BOOKS, TestData.MEMBERS, List.of(unknownBook))))
                .isInstanceOf(DataException.class)
                .hasMessageContaining("b99");

        Loan unknownMember = new Loan("b1", "m99", LocalDate.of(2026, 1, 1), null);
        assertThatThrownBy(() -> new Reports(new Library(TestData.BOOKS, TestData.MEMBERS, List.of(unknownMember))))
                .isInstanceOf(DataException.class)
                .hasMessageContaining("m99");
    }

    @Test
    @DisplayName("3.2 · topBooks — по числу выдач, при равенстве по названию")
    void topBooks() {
        assertThat(reports.topBooks(3)).containsExactly(
                new Stat("Dune", 3),
                new Stat("Clean Code", 2),
                new Stat("Children of Dune", 1));
    }

    @Test
    @DisplayName("3.3 · topBooks — книги без выдач в рейтинг не входят")
    void topBooksOnlyBorrowed() {
        assertThat(reports.topBooks(100))
                .as("выдавались 5 книг из 6")
                .extracting(Stat::name)
                .containsExactly("Dune", "Clean Code", "Children of Dune", "Effective Java", "Sapiens");
        assertThat(new Reports(new Library(TestData.BOOKS, TestData.MEMBERS, List.of())).topBooks(3)).isEmpty();
    }

    @Test
    @DisplayName("3.4 · loansByGenre — все жанры в порядке объявления, включая жанры без выдач")
    void loansByGenre() {
        assertThat(reports.loansByGenre()).containsExactly(
                entry(Genre.PROGRAMMING, 3L),
                entry(Genre.FICTION, 4L),
                entry(Genre.SCIENCE, 1L),
                entry(Genre.HISTORY, 0L));
    }
}
