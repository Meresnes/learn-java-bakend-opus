package course.ch01.inheritance;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Урок 2. Абстрактный класс: общий код + абстрактный метод для наследников (Template Method).
 */
public abstract class LibraryItem {

    private final String title;

    protected LibraryItem(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public String getTitle() {
        return title;
    }

    /** Сколько дней можно держать предмет. Каждый наследник решает сам. */
    public abstract int loanDays();

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. dueDate — дата, к которой предмет нужно вернуть.
    // ════════════════════════════════════════════════════════════════
    public LocalDate dueDate(LocalDate borrowedOn) {

        if (borrowedOn == null) {
            throw new IllegalArgumentException("Даты не существует");
        }

        return borrowedOn.plusDays(loanDays());
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. overdueDays — сколько дней просрочено.
    // ════════════════════════════════════════════════════════════════
    public long overdueDays(LocalDate borrowedOn, LocalDate today) {
        if (today == null || borrowedOn == null) {
            throw new IllegalArgumentException("Нет значений у параметров");
        }

        long overdueInDays = ChronoUnit.DAYS.between(dueDate(borrowedOn), today);

        return  overdueInDays < 0 ? 0 : overdueInDays;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. isOverdue — просрочен ли предмет.
    // ════════════════════════════════════════════════════════════════
    public boolean isOverdue(LocalDate borrowedOn, LocalDate today) {
        if (today == null || borrowedOn == null) {
            throw new IllegalArgumentException("Нет значений у параметров");
        }

        return overdueDays(borrowedOn, today) > 0;
    }
}
