package course.ch01.exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 5 · Исключения")
class ExceptionsTest {

    @Test
    @DisplayName("Шаг 1 · BookNotFoundException — сообщение, bookId, иерархия")
    void step01_bookNotFoundException() {
        BookNotFoundException e = new BookNotFoundException("b42");
        assertThat(e).hasMessage("Book not found: b42");
        assertThat(e.getBookId()).isEqualTo("b42");
        assertThat(e).isInstanceOf(LibraryException.class).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("Шаг 2 · Library.borrow и giveBack — успешный сценарий")
    void step02_borrowAndReturn() {
        Library lib = new Library(Map.of("b1", 2));
        lib.borrow("b1");
        assertThat(lib.available("b1")).isEqualTo(1);
        lib.giveBack("b1");
        assertThat(lib.available("b1")).isEqualTo(2);
    }

    @Test
    @DisplayName("Шаг 2 · Library — правильные типы исключений")
    void step02_borrowErrors() {
        Library lib = new Library(Map.of("b1", 1, "b2", 0));
        assertThatThrownBy(() -> lib.borrow("nope"))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book not found: nope");
        assertThatThrownBy(() -> lib.borrow("b2")).isInstanceOf(BookNotAvailableException.class);
        assertThatThrownBy(() -> lib.giveBack("nope")).isInstanceOf(BookNotFoundException.class);
        lib.borrow("b1");
        assertThatThrownBy(() -> lib.borrow("b1"))
                .as("последний экземпляр уже выдан")
                .isInstanceOf(BookNotAvailableException.class);
    }

    @Test
    @DisplayName("Шаг 3 · Library.tryBorrow ловит LibraryException")
    void step03_tryBorrow() {
        Library lib = new Library(Map.of("b1", 1));
        assertThat(lib.tryBorrow("b1")).isTrue();
        assertThat(lib.tryBorrow("b1")).as("нет экземпляров").isFalse();
        assertThat(lib.tryBorrow("nope")).as("нет книги").isFalse();
    }

    @Test
    @DisplayName("Шаг 4 · ConfigParser.parsePort — корректные значения")
    void step04_parsePortOk() throws InvalidConfigException {
        assertThat(ConfigParser.parsePort("8080")).isEqualTo(8080);
        assertThat(ConfigParser.parsePort(" 443 ")).isEqualTo(443);
    }

    @Test
    @DisplayName("Шаг 4 · ConfigParser.parsePort — ошибки и cause")
    void step04_parsePortErrors() {
        assertThatThrownBy(() -> ConfigParser.parsePort(null))
                .isInstanceOf(InvalidConfigException.class)
                .hasMessageContaining("required");
        assertThatThrownBy(() -> ConfigParser.parsePort("http"))
                .isInstanceOf(InvalidConfigException.class)
                .as("исходное NumberFormatException должно быть передано как cause")
                .hasCauseInstanceOf(NumberFormatException.class);
        assertThatThrownBy(() -> ConfigParser.parsePort("0")).isInstanceOf(InvalidConfigException.class);
        assertThatThrownBy(() -> ConfigParser.parsePort("70000")).isInstanceOf(InvalidConfigException.class);
    }

    @Test
    @DisplayName("Шаг 4 · ConfigParser.portOrDefault")
    void step04_portOrDefault() {
        assertThat(ConfigParser.portOrDefault("9090", 8080)).isEqualTo(9090);
        assertThat(ConfigParser.portOrDefault("oops", 8080)).isEqualTo(8080);
        assertThat(ConfigParser.portOrDefault(null, 8080)).isEqualTo(8080);
    }

    @Test
    @DisplayName("Шаг 5 · ResourceReader — успешное чтение закрывает ресурс")
    void step05_readerHappyPath() {
        TrackedResource r = new TrackedResource(List.of("a", "b"), false);
        assertThat(ResourceReader.readAllLines(r)).containsExactly("a", "b");
        assertThat(r.isClosed()).isTrue();
    }

    @Test
    @DisplayName("Шаг 5 · ResourceReader — ресурс закрыт и при ошибке (исправить)")
    void step05_readerClosesOnError() {
        TrackedResource r = new TrackedResource(List.of("a"), true);
        assertThatThrownBy(() -> ResourceReader.readAllLines(r))
                .as("исключение должно пролететь наружу")
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Disk error");
        assertThat(r.isClosed()).as("ресурс должен быть закрыт даже после ошибки — try-with-resources").isTrue();
    }
}
