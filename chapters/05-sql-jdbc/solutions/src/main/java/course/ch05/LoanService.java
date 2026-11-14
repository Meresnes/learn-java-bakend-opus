package course.ch05;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

/** ЭТАЛОН к уроку 5, шаги 6–7. */
public class LoanService {

    private final DataSource dataSource;

    public LoanService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void borrowBook(long bookId, long memberId, LocalDate date) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);            // начало транзакции
            try {
                // Условие copies > 0 в самом UPDATE: проверка и изменение за одно действие.
                int updated;
                try (PreparedStatement takeCopy = connection.prepareStatement(
                        "UPDATE books SET copies = copies - 1 WHERE id = ? AND copies > 0")) {
                    takeCopy.setLong(1, bookId);
                    updated = takeCopy.executeUpdate();
                }
                if (updated == 0) {
                    throw new IllegalStateException("No free copies of book " + bookId);
                }
                try (PreparedStatement addLoan = connection.prepareStatement(
                        "INSERT INTO loans (book_id, member_id, borrowed_on) VALUES (?, ?, ?)")) {
                    addLoan.setLong(1, bookId);
                    addLoan.setLong(2, memberId);
                    addLoan.setDate(3, Date.valueOf(date));
                    addLoan.executeUpdate();
                }
                connection.commit();                    // оба изменения применяются вместе
            } catch (SQLException | RuntimeException e) {
                connection.rollback();                  // или не применяется ни одно
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot borrow book " + bookId, e);
        }
    }
}
