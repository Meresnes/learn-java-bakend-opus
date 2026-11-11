package course.ch00;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 3 · TsToJava")
class TsToJavaTest {

    @ParameterizedTest(name = "Шаг 1 · httpStatusText({0}) = {1}")
    @CsvSource({
            "200, OK",
            "201, Created",
            "204, No Content",
            "400, Bad Request",
            "401, Unauthorized",
            "403, Forbidden",
            "404, Not Found",
            "500, Server Error",
            "503, Server Error",
            "302, Unknown",
            "600, Unknown"
    })
    void step01_httpStatusText(int code, String expected) {
        assertThat(TsToJava.httpStatusText(code)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Шаг 2 · formatPrice")
    void step02_formatPrice() {
        assertThat(TsToJava.formatPrice(1234)).isEqualTo("12.34 RUB");
        assertThat(TsToJava.formatPrice(5)).as("ведущий ноль и два знака").isEqualTo("0.05 RUB");
        assertThat(TsToJava.formatPrice(-500)).isEqualTo("-5.00 RUB");
        assertThat(TsToJava.formatPrice(0)).isEqualTo("0.00 RUB");
    }

    @Test
    @DisplayName("Шаг 3 · parseTags — trim, lowercase, без дублей и пустых")
    void step03_parseTags() {
        assertThat(TsToJava.parseTags(" Java, spring ,,JAVA, SQL"))
                .containsExactly("java", "spring", "sql");
    }

    @Test
    @DisplayName("Шаг 3 · parseTags — null и пустая строка")
    void step03_parseTagsEmpty() {
        assertThat(TsToJava.parseTags(null)).isEmpty();
        assertThat(TsToJava.parseTags("")).isEmpty();
        assertThat(TsToJava.parseTags(" , ,")).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · initials")
    void step04_initials() {
        assertThat(TsToJava.initials("ivan petrovich sidorov")).isEqualTo("I.P.S.");
        assertThat(TsToJava.initials("  Anna   Karenina ")).as("лишние пробелы").isEqualTo("A.K.");
        assertThat(TsToJava.initials("   ")).isEmpty();
    }

    @Test
    @DisplayName("Шаг 5 · maskEmail — корректные адреса")
    void step05_maskEmail() {
        assertThat(TsToJava.maskEmail("romeo@mail.com")).isEqualTo("r***o@mail.com");
        assertThat(TsToJava.maskEmail("a@b.io")).isEqualTo("a***@b.io");
    }

    @Test
    @DisplayName("Шаг 5 · maskEmail — некорректный адрес бросает IllegalArgumentException")
    void step05_maskEmailInvalid() {
        assertThatThrownBy(() -> TsToJava.maskEmail("broken"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("broken");
        assertThatThrownBy(() -> TsToJava.maskEmail("@mail.com"))
                .as("пустая локальная часть")
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 6 ★ · isStrongPassword")
    void step06_strongPassword() {
        assertThat(TsToJava.isStrongPassword("Secret123")).isTrue();
        assertThat(TsToJava.isStrongPassword("short1A")).as("меньше 8 символов").isFalse();
        assertThat(TsToJava.isStrongPassword("alllowercase1")).as("нет заглавной").isFalse();
        assertThat(TsToJava.isStrongPassword("NoDigitsHere")).as("нет цифры").isFalse();
        assertThat(TsToJava.isStrongPassword("With Space1")).as("есть пробел").isFalse();
        assertThat(TsToJava.isStrongPassword(null)).isFalse();
    }
}
