package course.ch02.comparators;

import java.time.LocalDate;

/**
 * Готовый код. Сотрудник. department может быть {@code null} (ещё не распределён).
 */
public record Employee(String name, String department, long salary, LocalDate hiredOn) {
}
