package course.ch10.loans;

import java.time.LocalDate;

/** Готовый код урока 2. Уведомления читателям (почта, push). В тестах его заменяет мок. */
public interface Notifier {

    void loanCreated(long memberId, String bookTitle, LocalDate dueDate);
}
