package course.ch10.loans;

import java.time.LocalDate;

/** Готовый код урока 2. Выдача книги читателю. У новой, ещё не сохранённой выдачи id равен null. */
public record Loan(Long id, long bookId, long memberId, LocalDate dueDate, LoanStatus status) {
}
