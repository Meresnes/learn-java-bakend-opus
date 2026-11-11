package project01;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 1. Этот файл менять не нужно. */
@DisplayName("Этап 1 · CsvParser")
class Stage1CsvParserTest {

    @Test
    @DisplayName("1.1 · строки разбиваются на значения, заголовок в результат не входит")
    void parsesRowsAndSkipsHeader() {
        List<List<String>> rows = CsvParser.parse(List.of(
                "id;name;city",
                "m1;Ann;Moscow",
                "m2;Bob;Kazan"), 3);
        assertThat(rows).containsExactly(
                List.of("m1", "Ann", "Moscow"),
                List.of("m2", "Bob", "Kazan"));
    }

    @Test
    @DisplayName("1.2 · пустые строки и комментарии пропускаются, заголовок — первая содержательная строка")
    void skipsBlankLinesAndComments() {
        List<List<String>> rows = CsvParser.parse(List.of(
                "# комментарий перед заголовком",
                "",
                "id;name;city",
                "   ",
                "m1;Ann;Moscow",
                "  # комментарий с отступом",
                "m2;Bob;Kazan"), 3);
        assertThat(rows).as("комментарий и пустая строка перед заголовком не считаются заголовком")
                .containsExactly(List.of("m1", "Ann", "Moscow"), List.of("m2", "Bob", "Kazan"));
    }

    @Test
    @DisplayName("1.3 · пробелы вокруг значений убираются")
    void trimsValues() {
        assertThat(CsvParser.parse(List.of("id;name;city", "  m1 ; Ann ;Moscow  "), 3))
                .containsExactly(List.of("m1", "Ann", "Moscow"));
    }

    @Test
    @DisplayName("1.4 · пустое значение в конце строки сохраняется как пустая строка")
    void keepsTrailingEmptyValue() {
        assertThat(CsvParser.parse(List.of("book;member;from;to", "b1;m1;2026-01-05;"), 4))
                .as("в строке четыре значения, последнее пустое")
                .containsExactly(List.of("b1", "m1", "2026-01-05", ""));
    }

    @Test
    @DisplayName("1.5 · неверное число значений — DataException с номером строки файла")
    void rejectsWrongColumnCount() {
        assertThatThrownBy(() -> CsvParser.parse(List.of(
                "id;name;city",
                "m1;Ann;Moscow",
                "",
                "m2;Bob"), 3))
                .isInstanceOf(DataException.class)
                .as("ошибка в четвёртой строке файла; номер считается с единицы и учитывает пустые строки")
                .hasMessageContaining("Line 4");
    }

    @Test
    @DisplayName("1.6 · файл без данных даёт пустой результат")
    void emptyInput() {
        assertThat(CsvParser.parse(List.of(), 3)).isEmpty();
        assertThat(CsvParser.parse(List.of("id;name;city"), 3)).as("только заголовок").isEmpty();
    }
}
