package project01;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Приёмочные тесты этапа 5. Этот файл менять не нужно. */
@DisplayName("Этап 5 · ReportFormatter")
class Stage5ReportFormatterTest {

    @Test
    @DisplayName("5.1 · ranking — нумерованные строки «место. название - количество»")
    void ranking() {
        assertThat(ReportFormatter.ranking(List.of(new Stat("Dune", 3), new Stat("Clean Code", 2))))
                .isEqualTo("1. Dune - 3\n2. Clean Code - 2");
    }

    @Test
    @DisplayName("5.2 · genres — строки «ЖАНР: количество» в порядке словаря")
    void genres() {
        Map<Genre, Long> data = new LinkedHashMap<>();
        data.put(Genre.PROGRAMMING, 3L);
        data.put(Genre.HISTORY, 0L);
        assertThat(ReportFormatter.genres(data)).isEqualTo("PROGRAMMING: 3\nHISTORY: 0");
    }

    @Test
    @DisplayName("5.3 · overdue — строки «читатель: книга (N days overdue)»")
    void overdue() {
        assertThat(ReportFormatter.overdue(List.of(
                new OverdueLoan("Kate", "Effective Java", 14),
                new OverdueLoan("Kate", "Dune", 10))))
                .isEqualTo("Kate: Effective Java (14 days overdue)\nKate: Dune (10 days overdue)");
    }

    @Test
    @DisplayName("5.4 · titles — маркированный список")
    void titles() {
        assertThat(ReportFormatter.titles(List.of("SPQR", "Sapiens"))).isEqualTo("- SPQR\n- Sapiens");
    }

    @Test
    @DisplayName("5.5 · для пустых данных любой отчёт — строка «(no data)»")
    void emptyReports() {
        assertThat(ReportFormatter.ranking(List.of())).isEqualTo("(no data)");
        assertThat(ReportFormatter.genres(Map.of())).isEqualTo("(no data)");
        assertThat(ReportFormatter.overdue(List.of())).isEqualTo("(no data)");
        assertThat(ReportFormatter.titles(List.of())).isEqualTo("(no data)");
    }

    @Test
    @DisplayName("5.6 · в конце текста нет лишнего перевода строки")
    void noTrailingNewline() {
        assertThat(ReportFormatter.titles(List.of("SPQR"))).isEqualTo("- SPQR");
    }
}
