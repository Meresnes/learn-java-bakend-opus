package course.ch01.inheritance;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Эталон к уроку 2. */
public abstract class LibraryItem {

    private final String title;

    protected LibraryItem(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public String getTitle() {
        return title;
    }

    public abstract int loanDays();

    public LocalDate dueDate(LocalDate borrowedOn) {
        return borrowedOn.plusDays(loanDays());
    }

    public long overdueDays(LocalDate borrowedOn, LocalDate today) {
        return Math.max(0, ChronoUnit.DAYS.between(dueDate(borrowedOn), today));
    }

    public boolean isOverdue(LocalDate borrowedOn, LocalDate today) {
        return overdueDays(borrowedOn, today) > 0;
    }
}
