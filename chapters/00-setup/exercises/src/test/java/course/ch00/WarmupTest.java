package course.ch00;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверки урока 2. Этот файл менять не нужно.
 * Запуск одного шага: зелёная стрелка слева от теста или
 * ./gradlew :ch00-setup:test --tests "*WarmupTest.step01*"
 */
@DisplayName("Урок 2")
class WarmupTest {

    // ───────── ШАГ 1 ─────────

    @Test
    @DisplayName("Шаг 1 · greet здоровается по имени и убирает пробелы по краям")
    void step01_greetByName() {
        assertThat(Warmup.greet("Ann")).isEqualTo("Hello, Ann!");
        assertThat(Warmup.greet("  Bob ")).as("пробелы по краям имени нужно убрать (strip)").isEqualTo("Hello, Bob!");
    }

    @Test
    @DisplayName("Шаг 1 · greet для null и пустого имени возвращает \"Hello, stranger!\"")
    void step01_greetStranger() {
        assertThat(Warmup.greet(null)).as("для null").isEqualTo("Hello, stranger!");
        assertThat(Warmup.greet("   ")).as("для строки из пробелов (isBlank)").isEqualTo("Hello, stranger!");
    }

    // ───────── ШАГ 2 ─────────

    @Test
    @DisplayName("Шаг 2 · sumEven складывает только чётные числа")
    void step02_sumEven() {
        assertThat(Warmup.sumEven(new int[]{1, 2, 3, 4})).as("2 + 4").isEqualTo(6);
        assertThat(Warmup.sumEven(new int[]{})).as("пустой массив").isZero();
        assertThat(Warmup.sumEven(new int[]{-2, -3})).as("-2 тоже чётное").isEqualTo(-2);
    }

    // ───────── ШАГ 3 ─────────

    @Test
    @DisplayName("Шаг 3 · average возвращает дробное среднее")
    void step03_averageIsFractional() {
        assertThat(Warmup.average(List.of(1, 2)))
                .as("среднее 1 и 2 должно быть 1.5. Деление int / int отбрасывает дробную часть")
                .isEqualTo(1.5);
        assertThat(Warmup.average(List.of(10))).isEqualTo(10.0);
    }

    @Test
    @DisplayName("Шаг 3 · average для пустого списка возвращает 0.0")
    void step03_averageOfEmpty() {
        assertThat(Warmup.average(List.of())).isEqualTo(0.0);
    }

    // ───────── ШАГ 4 ─────────

    @Test
    @DisplayName("Шаг 4 · sameLogin сравнивает содержимое строк, а не ссылки")
    void step04_sameLoginComparesContent() {
        String fromRequest = new String("admin"); // так приходят строки из HTTP-запроса или БД
        assertThat(Warmup.sameLogin("admin", fromRequest))
                .as("строки с одинаковым содержимым. Оператор == сравнивает ссылки, нужен equals")
                .isTrue();
        assertThat(Warmup.sameLogin("admin", "root")).isFalse();
    }

    @Test
    @DisplayName("Шаг 4 · sameLogin не учитывает регистр")
    void step04_sameLoginIgnoresCase() {
        assertThat(Warmup.sameLogin("Admin", "aDMIN")).as("используй equalsIgnoreCase").isTrue();
    }

    @Test
    @DisplayName("Шаг 4 · sameLogin возвращает false, если есть null")
    void step04_sameLoginWithNull() {
        assertThat(Warmup.sameLogin(null, null)).as("null и null — это не одинаковые логины").isFalse();
        assertThat(Warmup.sameLogin("admin", null)).isFalse();
        assertThat(Warmup.sameLogin(null, "admin")).isFalse();
    }

    // ───────── ШАГ 5 ─────────

    @Test
    @DisplayName("Шаг 5 · fizzBuzz возвращает список от 1 до n")
    void step05_fizzBuzz() {
        assertThat(Warmup.fizzBuzz(5)).containsExactly("1", "2", "Fizz", "4", "Buzz");
        assertThat(Warmup.fizzBuzz(15)).as("должно быть 15 элементов").hasSize(15);
        assertThat(Warmup.fizzBuzz(15).get(14))
                .as("15 делится и на 3, и на 5. Проверка на 15 должна стоять первой")
                .isEqualTo("FizzBuzz");
        assertThat(Warmup.fizzBuzz(0)).as("для n = 0 список пустой").isEmpty();
    }

    // ───────── ШАГ 6 ─────────

    @Test
    @DisplayName("Шаг 6 · isPalindrome учитывает только буквы и цифры, без регистра")
    void step06_isPalindrome() {
        assertThat(Warmup.isPalindrome("Racecar")).as("регистр не учитывается").isTrue();
        assertThat(Warmup.isPalindrome("A man, a plan, a canal: Panama"))
                .as("пробелы и знаки препинания не учитываются")
                .isTrue();
        assertThat(Warmup.isPalindrome("hello")).isFalse();
        assertThat(Warmup.isPalindrome("")).as("пустая строка — палиндром").isTrue();
    }

    // ───────── ШАГ 7 ─────────

    @Test
    @DisplayName("Шаг 7 ★ · wordFrequency считает слова без учёта регистра")
    void step07_wordFrequency() {
        assertThat(Warmup.wordFrequency("Java, java! JS?"))
                .containsExactlyInAnyOrderEntriesOf(Map.of("java", 2, "js", 1));
        assertThat(Warmup.wordFrequency("Привет, мир. Мир!"))
                .as("кириллица — тоже буквы")
                .containsExactlyInAnyOrderEntriesOf(Map.of("привет", 1, "мир", 2));
        assertThat(Warmup.wordFrequency("   "))
                .as("пустую строку после split нужно пропустить, а не считать словом")
                .isEmpty();
    }
}
