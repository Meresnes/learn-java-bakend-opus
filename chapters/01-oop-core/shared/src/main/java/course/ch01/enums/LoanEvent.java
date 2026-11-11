package course.ch01.enums;

import java.time.LocalDate;

/**
 * Готовый код (общий для exercises и solutions).
 * Закрытая иерархия событий выдачи — аналог discriminated union из TypeScript.
 */
public sealed interface LoanEvent permits LoanEvent.Borrowed, LoanEvent.Returned, LoanEvent.Lost {

    String bookId();

    record Borrowed(String bookId, LocalDate date) implements LoanEvent {}

    record Returned(String bookId, int overdueDays) implements LoanEvent {}

    record Lost(String bookId, long priceCents) implements LoanEvent {}
}
