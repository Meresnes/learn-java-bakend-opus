package project01;

import java.time.LocalDate;

/**
 * Готовый код. Выдача книги читателю.
 *
 * @param returnedOn дата возврата или {@code null}, если книга ещё на руках
 */
public record Loan(String bookId, String memberId, LocalDate borrowedOn, LocalDate returnedOn) {

    public boolean isActive() {
        return returnedOn == null;
    }
}
