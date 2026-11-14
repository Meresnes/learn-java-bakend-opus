package course.ch05;

import javax.sql.DataSource;
import java.time.LocalDate;

/**
 * УРОК 5, ШАГИ 6–7. Выдача книги: два изменения в базе как одно целое.
 *
 * Теория и задания: chapters/05-sql-jdbc/theory/05-dao-transactions.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*LoanServiceTest.step06*"
 */
public class LoanService {

    private final DataSource dataSource;

    public LoanService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГИ 6 и 7 ★. borrowBook — выдать книгу читателю.
    // ════════════════════════════════════════════════════════════════
    public void borrowBook(long bookId, long memberId, LocalDate date) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
