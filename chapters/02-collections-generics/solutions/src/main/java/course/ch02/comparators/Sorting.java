package course.ch02.comparators;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Sorting {

    public static List<Employee> byName(List<Employee> list) {
        return sorted(list, Comparator.comparing(Employee::name));
    }

    public static List<Employee> bySalaryDescThenName(List<Employee> list) {
        return sorted(list, Comparator.comparingLong(Employee::salary).reversed()
                .thenComparing(Employee::name));
    }

    public static List<Employee> byDepartmentThenHiredOn(List<Employee> list) {
        return sorted(list, Comparator
                .comparing(Employee::department, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Employee::hiredOn));
    }

    public static Comparator<Employee> comparatorFor(String sortParam) {
        boolean desc = sortParam.startsWith("-");
        String field = desc ? sortParam.substring(1) : sortParam;
        Comparator<Employee> cmp = switch (field) {
            case "name" -> Comparator.comparing(Employee::name);
            case "salary" -> Comparator.comparingLong(Employee::salary);
            case "hiredOn" -> Comparator.comparing(Employee::hiredOn);
            default -> throw new IllegalArgumentException("Unknown sort field: " + field);
        };
        return desc ? cmp.reversed() : cmp;
    }

    private static List<Employee> sorted(List<Employee> list, Comparator<Employee> cmp) {
        List<Employee> copy = new ArrayList<>(list);
        copy.sort(cmp);
        return copy;
    }
}
