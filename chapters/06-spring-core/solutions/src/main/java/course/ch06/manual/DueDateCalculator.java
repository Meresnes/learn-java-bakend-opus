package course.ch06.manual;

import java.time.Clock;
import java.time.LocalDate;

/** ЭТАЛОН к уроку 1, шаг 2. */
public class DueDateCalculator {

    private final Clock clock;
    private final int loanDays;

    public DueDateCalculator(Clock clock, int loanDays) {
        this.clock = clock;
        this.loanDays = loanDays;
    }

    public LocalDate dueDate() {
        return LocalDate.now(clock).plusDays(loanDays);
    }

    public boolean isOverdue(LocalDate dueDate) {
        return LocalDate.now(clock).isAfter(dueDate);
    }
}
