package course.ch02.comparators;

import java.util.ArrayList;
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
        Comparator<Employee> byName = Comparator.comparing(Employee::name);
        List<Employee> newList = new ArrayList<>(list);
        newList.sort(byName);

        return newList;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. bySalaryDescThenName — по зарплате по убыванию, затем по имени.
    // ════════════════════════════════════════════════════════════════
    public static List<Employee> bySalaryDescThenName(List<Employee> list) {
        List<Employee> copy = new ArrayList<>(list);

        Comparator<Employee> bySalAndName = Comparator
                .comparing(Employee::salary)
                .reversed()
                .thenComparing(Employee::name);

        copy.sort(bySalAndName);

        return copy;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. byDepartmentThenHiredOn — по отделу, внутри отдела по дате найма.
    // ════════════════════════════════════════════════════════════════
    public static List<Employee> byDepartmentThenHiredOn(List<Employee> list) {
        List<Employee> copy = new ArrayList<>(list);

        Comparator<Employee> byDepartment = Comparator
                .comparing(Employee::department, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Employee::hiredOn);

        copy.sort(byDepartment);

        return copy;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. comparatorFor — компаратор по параметру сортировки из запроса.
    // ════════════════════════════════════════════════════════════════
    public static Comparator<Employee> comparatorFor(String sortParam) {
        ArrayList<String> availableFields = new ArrayList<>();
        String parsedParam = sortParam.startsWith("-") ? sortParam.substring(1) : sortParam;

        availableFields.add("name");
        availableFields.add("salary");
        availableFields.add("hiredOn");

        if (!availableFields.contains(parsedParam)) {
            throw new IllegalArgumentException("Error");
        }


        Comparator<Employee> cmp = switch (parsedParam) {
            case "name" -> Comparator.comparing(Employee::name);
            case "salary" -> Comparator.comparing(Employee::salary);
            case "hiredOn"-> Comparator.comparing(Employee::hiredOn);
            default -> Comparator.comparing(Employee::name);
        };


        return sortParam.startsWith("-") ? cmp.reversed(): cmp;


    }
}
