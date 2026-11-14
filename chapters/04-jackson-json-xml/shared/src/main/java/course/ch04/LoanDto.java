package course.ch04;

import java.time.LocalDate;

/** Готовый код. Выдача книги для урока 1 (пример объекта с датой). */
public record LoanDto(String bookId, String member, LocalDate borrowedOn) {
}
