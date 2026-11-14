package course.ch06.spring;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Срок возврата: 14 дней с сегодняшнего дня.
 */
@Component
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
