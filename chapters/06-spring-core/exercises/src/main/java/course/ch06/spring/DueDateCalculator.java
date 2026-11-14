package course.ch06.spring;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Срок возврата: 14 дней с сегодняшнего дня.
 *
 * УРОК 2, ШАГ 3. Сделай класс бином. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/02-spring-container.md
 */
public class DueDateCalculator {

    static final int LOAN_DAYS = 14;

    private final Clock clock;

    public DueDateCalculator(Clock clock) {
        this.clock = clock;
    }

    public LocalDate dueDate() {
        return LocalDate.now(clock).plusDays(LOAN_DAYS);
    }
}
