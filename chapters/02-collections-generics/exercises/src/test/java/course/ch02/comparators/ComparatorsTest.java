package course.ch02.comparators;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 3 · Comparable и Comparator")
class ComparatorsTest {

    private static final Employee ANN = new Employee("Ann", "IT", 3000, LocalDate.of(2020, 5, 1));
    private static final Employee BOB = new Employee("Bob", "HR", 2000, LocalDate.of(2019, 1, 10));
    private static final Employee KATE = new Employee("Kate", "IT", 3000, LocalDate.of(2018, 3, 15));
    private static final Employee DAN = new Employee("Dan", null, 1500, LocalDate.of(2021, 7, 7));
    private static final List<Employee> ALL = List.of(ANN, BOB, KATE, DAN);

    private static List<String> names(List<Employee> list) {
        List<String> names = new ArrayList<>();
        for (Employee e : list) names.add(e.name());
        return names;
    }

    @Test
    @DisplayName("Шаг 1 · byName, входной список не меняется")
    void step01_byName() {
        assertThat(names(Sorting.byName(ALL))).containsExactly("Ann", "Bob", "Dan", "Kate");
        assertThat(ALL).as("ALL — неизменяемый List.of, его нельзя сортировать на месте").containsExactly(ANN, BOB, KATE, DAN);
    }

    @Test
    @DisplayName("Шаг 2 · bySalaryDescThenName")
    void step02_bySalaryDesc() {
        assertThat(names(Sorting.bySalaryDescThenName(ALL)))
                .as("3000: Ann и Kate (по имени), потом Bob, потом Dan")
                .containsExactly("Ann", "Kate", "Bob", "Dan");
    }

    @Test
    @DisplayName("Шаг 3 · byDepartmentThenHiredOn — null-отдел в конце")
    void step03_byDepartment() {
        assertThat(names(Sorting.byDepartmentThenHiredOn(ALL)))
                .containsExactly("Bob", "Kate", "Ann", "Dan");
    }

    @Test
    @DisplayName("Шаг 4 · comparatorFor — sort-параметр из запроса")
    void step04_comparatorFor() {
        List<Employee> copy = new ArrayList<>(ALL);
        copy.sort(Sorting.comparatorFor("salary"));
        assertThat(copy.get(0)).isEqualTo(DAN);
        copy.sort(Sorting.comparatorFor("-hiredOn"));
        assertThat(names(copy)).containsExactly("Dan", "Ann", "Bob", "Kate");
        copy.sort(Sorting.comparatorFor("name"));
        assertThat(names(copy)).containsExactly("Ann", "Bob", "Dan", "Kate");
        assertThatThrownBy(() -> Sorting.comparatorFor("password")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 5 · Version.parse")
    void step05_versionParse() {
        assertThat(Version.parse("1.10.3")).isEqualTo(new Version(1, 10, 3));
        assertThatThrownBy(() -> Version.parse("1.2")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Version.parse("1.x.3")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Version.parse("1.-2.3")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 5 · Version.compareTo — числовой, а не строковый порядок")
    void step05_versionOrder() {
        List<Version> versions = new ArrayList<>();
        for (String s : List.of("1.10.0", "1.9.2", "1.2.10", "1.2.9", "0.9.9")) {
            versions.add(Version.parse(s));
        }
        versions.sort(null); // null = естественный порядок (compareTo)
        assertThat(versions).extracting(Version::toString)
                .containsExactly("0.9.9", "1.2.9", "1.2.10", "1.9.2", "1.10.0");
        assertThat(Version.parse("2.0.0").compareTo(Version.parse("2.0.0"))).isZero();
    }
}
