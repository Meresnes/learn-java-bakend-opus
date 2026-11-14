package course.ch06.manual;

import java.time.Clock;
import java.time.LocalDate;

/**
 * УРОК 1, ШАГ 2. Срок возврата книги.
 *
 * Теория и задания: chapters/06-spring-core/theory/01-dependency-injection.md
 * Проверка шага:    ./gradlew :ch06-spring-core:test --tests "*ManualDiTest.step02*"
 */
public class DueDateCalculator {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. Конструктор — часы и срок выдачи в днях.
    // ════════════════════════════════════════════════════════════════
    public DueDateCalculator(Clock clock, int loanDays) {
        // твой код здесь ↓
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. dueDate — дата, к которой вернуть книгу, выданную сегодня.
    // ════════════════════════════════════════════════════════════════
    public LocalDate dueDate() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. isOverdue — просрочен ли сегодня срок возврата.
    // ════════════════════════════════════════════════════════════════
    public boolean isOverdue(LocalDate dueDate) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }
}
