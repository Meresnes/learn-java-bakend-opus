package course.ch03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
class LambdasTest {

    @Test
    @DisplayName("Шаг 1 · longerThan возвращает условие на длину строки")
    void step01_longerThan() {
        Predicate<String> longerThan3 = Lambdas.longerThan(3);
        assertThat(longerThan3.test("java")).isTrue();
        assertThat(longerThan3.test("sql")).as("ровно 3 символа — не длиннее трёх").isFalse();
        assertThat(Lambdas.longerThan(0).test("")).isFalse();
    }

    @Test
    @DisplayName("Шаг 2 · normalizer убирает пробелы по краям и понижает регистр")
    void step02_normalizer() {
        Function<String, String> normalize = Lambdas.normalizer();
        assertThat(normalize.apply("  HeLLo ")).isEqualTo("hello");
        assertThat(normalize.apply("java")).isEqualTo("java");
    }

    @Test
    @DisplayName("Шаг 3 · filter оставляет подходящие элементы в исходном порядке")
    void step03_filter() {
        assertThat(Lambdas.filter(List.of(1, 2, 3, 4), n -> n % 2 == 0)).containsExactly(2, 4);
        assertThat(Lambdas.filter(List.of("a", "", "b"), s -> !s.isEmpty())).containsExactly("a", "b");
        assertThat(Lambdas.filter(List.<String>of(), s -> true)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · mapAll преобразует каждый элемент")
    void step04_mapAll() {
        assertThat(Lambdas.mapAll(List.of("a", "bbb"), String::length)).containsExactly(1, 3);
        assertThat(Lambdas.mapAll(List.of(1, 2), n -> "#" + n)).containsExactly("#1", "#2");
    }

    @Test
    @DisplayName("Шаг 5 · counter выдаёт 1, 2, 3, и счётчики независимы")
    void step05_counter() {
        Supplier<Integer> first = Lambdas.counter();
        assertThat(first.get()).isEqualTo(1);
        assertThat(first.get()).isEqualTo(2);
        assertThat(first.get()).isEqualTo(3);
        Supplier<Integer> second = Lambdas.counter();
        assertThat(second.get()).as("у нового счётчика своя нумерация").isEqualTo(1);
        assertThat(first.get()).as("первый счётчик продолжает с того же места").isEqualTo(4);
    }

    @Test
    @DisplayName("Шаг 6 ★ · allOf объединяет условия через «и»")
    void step06_allOf() {
        Predicate<String> rule = Lambdas.allOf(List.of(
                s -> s.length() >= 3,
                s -> s.startsWith("j"),
                s -> !s.contains(" ")));
        assertThat(rule.test("java")).isTrue();
        assertThat(rule.test("js")).as("слишком короткая").isFalse();
        assertThat(rule.test("kotlin")).as("не начинается с j").isFalse();
        assertThat(Lambdas.<String>allOf(List.of()).test("anything")).as("нет условий — подходит всё").isTrue();
    }
}
