package course.ch02.comparators;

import java.util.Comparator;
import java.util.List;

/**
 * Урок 3. Comparator-цепочки. Все методы возвращают НОВЫЙ список, входной не меняют
 * (он может быть неизменяемым {@code List.of(...)}).
 */
public class Sorting {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. byName — сортировка по имени.
    // ════════════════════════════════════════════════════════════════
    public static List<Employee> byName(List<Employee> list) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. bySalaryDescThenName — по зарплате по убыванию, затем по имени.
    // ════════════════════════════════════════════════════════════════
    public static List<Employee> bySalaryDescThenName(List<Employee> list) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. byDepartmentThenHiredOn — по отделу, внутри отдела по дате найма.
    // ════════════════════════════════════════════════════════════════
    public static List<Employee> byDepartmentThenHiredOn(List<Employee> list) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. comparatorFor — компаратор по параметру сортировки из запроса.
    // ════════════════════════════════════════════════════════════════
    public static Comparator<Employee> comparatorFor(String sortParam) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }
}
