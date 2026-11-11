package project01;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Приёмочные тесты этапа 4. Этот файл менять не нужно. */
@DisplayName("Этап 4 · Reports: читатели и просрочки")
class Stage4ReportsTest {

    private final Reports reports = new Reports(TestData.library());

    @Test
    @DisplayName("4.1 · mostActiveMembers — по числу выдач, при равенстве по имени")
    void mostActiveMembers() {
        assertThat(reports.mostActiveMembers(2)).containsExactly(new Stat("Ann", 3), new Stat("Bob", 3));
        assertThat(reports.mostActiveMembers(10))
                .as("читатель без выдач (Dan) в рейтинг не входит")
                .containsExactly(new Stat("Ann", 3), new Stat("Bob", 3), new Stat("Kate", 2));
    }

    @Test
    @DisplayName("4.2 · overdue — книги на руках дольше срока, самые просроченные сверху")
    void overdue() {
        assertThat(reports.overdue(LocalDate.of(2026, 3, 1), 14)).containsExactly(
                new OverdueLoan("Kate", "Effective Java", 14),
                new OverdueLoan("Kate", "Dune", 10));
    }

    @Test
    @DisplayName("4.3 · overdue — ровно срок ещё не просрочка, возвращённые книги не учитываются")
    void overdueEdgeCases() {
        assertThat(reports.overdue(LocalDate.of(2026, 2, 15), 14))
                .as("Effective Java выдана 1 февраля: 15 февраля идёт ровно 14-й день")
                .isEmpty();
        assertThat(reports.overdue(LocalDate.of(2026, 2, 16), 14))
                .containsExactly(new OverdueLoan("Kate", "Effective Java", 1));
    }

    @Test
    @DisplayName("4.4 · neverBorrowed — названия книг без единой выдачи, по алфавиту")
    void neverBorrowed() {
        assertThat(reports.neverBorrowed()).containsExactly("SPQR");
        assertThat(new Reports(new Library(TestData.BOOKS, TestData.MEMBERS, List.of())).neverBorrowed())
                .as("выдач нет — в списке все книги по алфавиту")
                .containsExactly("Children of Dune", "Clean Code", "Dune", "Effective Java", "SPQR", "Sapiens");
    }
}
