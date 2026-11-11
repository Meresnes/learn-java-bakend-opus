package course.ch02.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 5 · Утилиты JDK")
class UtilitiesTest {

    @Test
    @DisplayName("Шаг 1 · requireNonBlank")
    void step01_requireNonBlank() {
        assertThat(UtilityTasks.requireNonBlank("  Ann ", "name")).isEqualTo("Ann");
        assertThatThrownBy(() -> UtilityTasks.requireNonBlank(null, "email"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("email must not be null");
        assertThatThrownBy(() -> UtilityTasks.requireNonBlank("  ", "email"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("email must not be blank");
    }

    @Test
    @DisplayName("Шаг 2 · chunk")
    void step02_chunk() {
        assertThat(UtilityTasks.chunk(List.of(1, 2, 3, 4, 5), 2))
                .containsExactly(List.of(1, 2), List.of(3, 4), List.of(5));
        assertThat(UtilityTasks.chunk(List.of(1, 2, 3), 3)).containsExactly(List.of(1, 2, 3));
        assertThat(UtilityTasks.chunk(List.of(), 3)).isEmpty();
        assertThatThrownBy(() -> UtilityTasks.chunk(List.of(1), 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 3 · withExtra возвращает изменяемый список (исправить)")
    void step03_withExtra() {
        List<String> result = UtilityTasks.withExtra(new String[]{"a", "b"}, "c");
        assertThat(result).containsExactly("a", "b", "c");
        result.add("d");
        assertThat(result).as("список должен оставаться изменяемым").hasSize(4);
    }

    @Test
    @DisplayName("Шаг 4 · sortedCopy не меняет исходный массив")
    void step04_sortedCopy() {
        int[] source = {3, 1, 2};
        assertThat(UtilityTasks.sortedCopy(source)).containsExactly(1, 2, 3);
        assertThat(source).as("исходный массив не изменился").containsExactly(3, 1, 2);
    }

    @Test
    @DisplayName("Шаг 5 · mostFrequent")
    void step05_mostFrequent() {
        assertThat(UtilityTasks.mostFrequent(List.of("b", "a", "b", "a", "c"))).contains("a");
        assertThat(UtilityTasks.mostFrequent(List.of("x", "y", "y"))).contains("y");
        assertThat(UtilityTasks.mostFrequent(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 6 ★ · joinNonEmpty")
    void step06_joinNonEmpty() {
        assertThat(UtilityTasks.joinNonEmpty(Arrays.asList("a", null, "", "b"), ", ")).isEqualTo("a, b");
        assertThat(UtilityTasks.joinNonEmpty(Arrays.asList(null, ""), "-")).isEmpty();
    }
}
