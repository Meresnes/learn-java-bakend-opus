package course.ch03;

import java.time.LocalDate;

/**
 * Готовый код. Выдача книги читателю.
 *
 * @param borrowedOn дата выдачи
 * @param returnedOn дата возврата или {@code null}, если книга ещё на руках
 */
public record Loan(String bookTitle, String member, LocalDate borrowedOn, LocalDate returnedOn) {

    /** Книга ещё не возвращена. */
    public boolean isActive() {
        return returnedOn == null;
    }
}
