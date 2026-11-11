package course.ch02.generics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

@DisplayName("Урок 1 · Generics")
class GenericsTest {

    @Test
    @DisplayName("Шаг 1 · Page — totalPages и hasNext")
    void step01_pageMeta() {
        assertThat(new Page<>(List.of("a"), 0, 3, 10).totalPages()).isEqualTo(4);
        assertThat(new Page<>(List.of("a"), 0, 3, 9).totalPages()).isEqualTo(3);
        assertThat(new Page<String>(List.of(), 0, 5, 0).totalPages()).isZero();
        assertThat(new Page<>(List.of("a"), 0, 3, 10).hasNext()).isTrue();
        assertThat(new Page<>(List.of("a"), 3, 3, 10).hasNext()).as("последняя страница").isFalse();
    }

    @Test
    @DisplayName("Шаг 1 · Page — валидация и защитная копия")
    void step01_pageValidation() {
        assertThatThrownBy(() -> new Page<>(List.of(), -1, 10, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Page<>(List.of(), 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Page<>(List.of(), 0, 10, -5)).isInstanceOf(IllegalArgumentException.class);
        List<String> source = new ArrayList<>(List.of("a"));
        Page<String> page = new Page<>(source, 0, 10, 1);
        source.add("b");
        assertThat(page.content()).containsExactly("a");
    }

    @Test
    @DisplayName("Шаг 2 · Page.map")
    void step02_pageMap() {
        Page<Integer> lengths = new Page<>(List.of("a", "bbb"), 1, 2, 5).map(String::length);
        assertThat(lengths.content()).containsExactly(1, 3);
        assertThat(lengths.page()).isEqualTo(1);
        assertThat(lengths.size()).isEqualTo(2);
        assertThat(lengths.totalElements()).isEqualTo(5);
    }

    @Test
    @DisplayName("Шаг 3 · firstOrDefault")
    void step03_firstOrDefault() {
        assertThat(GenericUtils.firstOrDefault(List.of("a", "b"), "none")).isEqualTo("a");
        assertThat(GenericUtils.firstOrDefault(List.of(), "none")).isEqualTo("none");
        assertThat(GenericUtils.firstOrDefault(List.of(42), 0)).isEqualTo(42);
    }

    @Test
    @DisplayName("Шаг 4 · max для разных Comparable-типов")
    void step04_max() {
        assertThat(GenericUtils.max(List.of(3, 9, 1))).isEqualTo(9);
        assertThat(GenericUtils.max(Set.of("pear", "apple", "zucchini"))).isEqualTo("zucchini");
        assertThat(GenericUtils.max(List.of(LocalDate.of(2026, 1, 1), LocalDate.of(2025, 12, 31))))
                .isEqualTo(LocalDate.of(2026, 1, 1));
        assertThatThrownBy(() -> GenericUtils.max(List.<Integer>of())).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Шаг 5 · sum (? extends) и fillWithRange (? super)")
    void step05_wildcards() {
        assertThat(GenericUtils.sum(List.of(1, 2, 3))).isEqualTo(6.0);
        assertThat(GenericUtils.sum(Set.of(0.5, 1.25))).isCloseTo(1.75, within(1e-9));
        assertThat(GenericUtils.sum(List.of(10L, 20L))).isEqualTo(30.0);

        List<Number> numbers = new ArrayList<>(List.of(0.5));
        GenericUtils.fillWithRange(numbers, 1, 4);
        assertThat(numbers).containsExactly(0.5, 1, 2, 3);

        List<Object> objects = new ArrayList<>();
        GenericUtils.fillWithRange(objects, 5, 5);
        assertThat(objects).as("пустой диапазон").isEmpty();
    }

    @Test
    @DisplayName("Шаг 6 ★ · invert")
    void step06_invert() {
        assertThat(GenericUtils.invert(Map.of("RU", "Russia", "DE", "Germany")))
                .containsExactlyInAnyOrderEntriesOf(Map.of("Russia", "RU", "Germany", "DE"));
        assertThat(GenericUtils.invert(Map.of())).isEmpty();
        assertThatThrownBy(() -> GenericUtils.invert(Map.of("a", 1, "b", 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
