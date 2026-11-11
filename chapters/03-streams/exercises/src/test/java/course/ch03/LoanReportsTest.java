package course.ch03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static course.ch03.Fixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

/** Проверки урока 5. Этот файл менять не нужно. */
@DisplayName("Урок 5")
class LoanReportsTest {

    @Test
    @DisplayName("Шаг 1 · activeLoans — невозвращённые, от давних к недавним")
    void step01_activeLoans() {
        assertThat(LoanReports.activeLoans(LOANS)).containsExactly(L2, L4, L5);
        assertThat(LoanReports.activeLoans(List.of(L1, L3))).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · overdue — на руках дольше разрешённого срока")
    void step02_overdue() {
        assertThat(LoanReports.overdue(LOANS, LocalDate.of(2026, 3, 1), 14)).containsExactly(L2, L4);
        assertThat(LoanReports.overdue(LOANS, LocalDate.of(2026, 2, 24), 14))
                .as("L4 выдана 10 февраля: 24 февраля идёт ровно 14-й день, это ещё не просрочка")
                .containsExactly(L2);
        assertThat(LoanReports.overdue(List.of(L1), LocalDate.of(2027, 1, 1), 14))
                .as("возвращённая книга не может быть просрочена").isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · countByMonth — число выдач по месяцам, месяцы по порядку")
    void step03_countByMonth() {
        Map<YearMonth, Long> result = LoanReports.countByMonth(LOANS);
        assertThat(result).containsExactly(
                entry(YearMonth.of(2026, 1), 2L),
                entry(YearMonth.of(2026, 2), 3L));
    }

    @Test
    @DisplayName("Шаг 4 · averageDurationDays — среднее по возвращённым книгам")
    void step04_averageDurationDays() {
        assertThat(LoanReports.averageDurationDays(LOANS)).as("10 и 20 дней").isEqualTo(15.0);
        assertThat(LoanReports.averageDurationDays(List.of(L2, L4)))
                .as("возвращённых книг нет — возвращаем 0.0").isEqualTo(0.0);
    }

    @Test
    @DisplayName("Шаг 5 · parseLoan разбирает строку с датой возврата и без неё")
    void step05_parseLoan() {
        assertThat(LoanReports.parseLoan("Clean Code;ann;2026-01-05;2026-01-15")).isEqualTo(L1);
        assertThat(LoanReports.parseLoan("Dune;bob;2026-01-20;")).as("пустая дата возврата — книга на руках").isEqualTo(L2);
        assertThat(LoanReports.parseLoan(" Sapiens ; ann ; 2026-02-01 ; 2026-02-21 "))
                .as("пробелы вокруг значений не мешают").isEqualTo(L3);
    }

    @Test
    @DisplayName("Шаг 5 · parseLoan отвергает некорректные строки")
    void step05_parseLoanInvalid() {
        assertThatThrownBy(() -> LoanReports.parseLoan("Dune;bob"))
                .as("полей должно быть четыре").isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LoanReports.parseLoan("Dune;bob;20.01.2026;"))
                .as("дата не в формате ГГГГ-ММ-ДД").isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 6 ★ · parseLoans пропускает пустые строки и комментарии")
    void step06_parseLoans() {
        List<String> lines = List.of(
                "# book;member;borrowed;returned",
                "Clean Code;ann;2026-01-05;2026-01-15",
                "",
                "   ",
                "Dune;bob;2026-01-20;");
        assertThat(LoanReports.parseLoans(lines)).containsExactly(L1, L2);
        assertThat(LoanReports.parseLoans(List.of())).isEmpty();
    }
}
