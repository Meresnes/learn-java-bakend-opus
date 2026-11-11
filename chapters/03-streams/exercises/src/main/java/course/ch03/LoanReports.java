package course.ch03;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * УРОК 5. Даты (java.time) и стримы: отчёты по выдачам.
 *
 * Теория и задания: chapters/03-streams/theory/05-dates-and-parsing.md
 * Проверка шага:    ./gradlew :ch03-streams:test --tests "*LoanReportsTest.step01*"
 */
public class LoanReports {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. activeLoans — книги, которые сейчас на руках.
    // ════════════════════════════════════════════════════════════════
    public static List<Loan> activeLoans(List<Loan> loans) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. overdue — просроченные выдачи на указанную дату.
    // ════════════════════════════════════════════════════════════════
    public static List<Loan> overdue(List<Loan> loans, LocalDate today, int maxDays) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. countByMonth — сколько книг выдано в каждом месяце.
    // ════════════════════════════════════════════════════════════════
    public static Map<YearMonth, Long> countByMonth(List<Loan> loans) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. averageDurationDays — сколько дней в среднем держат книгу.
    // ════════════════════════════════════════════════════════════════
    public static double averageDurationDays(List<Loan> loans) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. parseLoan — выдача из строки файла.
    // ════════════════════════════════════════════════════════════════
    public static Loan parseLoan(String line) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. parseLoans — все выдачи из строк файла.
    // ════════════════════════════════════════════════════════════════
    public static List<Loan> parseLoans(List<String> lines) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
