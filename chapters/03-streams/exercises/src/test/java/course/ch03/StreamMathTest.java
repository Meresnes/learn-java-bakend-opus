package course.ch03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static course.ch03.Fixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Проверки урока 3. Этот файл менять не нужно. */
@DisplayName("Урок 3")
class StreamMathTest {

    @Test
    @DisplayName("Шаг 1 · totalPrice складывает цены")
    void step01_totalPrice() {
        assertThat(StreamMath.totalPrice(BOOKS)).isEqualTo(17_100);
        assertThat(StreamMath.totalPrice(List.of())).isZero();
    }

    @Test
    @DisplayName("Шаг 2 · averageRating — среднее, для пустого списка 0.0")
    void step02_averageRating() {
        assertThat(StreamMath.averageRating(BOOKS)).isCloseTo(25.9 / 6, within(1e-9));
        assertThat(StreamMath.averageRating(List.of())).as("книг нет — среднего нет, возвращаем 0.0").isEqualTo(0.0);
    }

    @Test
    @DisplayName("Шаг 3 · mostExpensive — самая дорогая книга или пусто")
    void step03_mostExpensive() {
        assertThat(StreamMath.mostExpensive(BOOKS)).contains(EFFECTIVE_JAVA);
        assertThat(StreamMath.mostExpensive(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · squaresUpTo — квадраты от 1 до n")
    void step04_squaresUpTo() {
        assertThat(StreamMath.squaresUpTo(4)).containsExactly(1, 4, 9, 16);
        assertThat(StreamMath.squaresUpTo(0)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 5 · longestTitle — самое длинное название")
    void step05_longestTitle() {
        assertThat(StreamMath.longestTitle(BOOKS)).contains("Clean Architecture");
        assertThat(StreamMath.longestTitle(List.of(DUNE, SAPIENS))).contains("Sapiens");
        Book tidyFirst = new Book("Tidy First", "Kent Beck", 2023, Genre.PROGRAMMING, 3000, 4.1, List.of());
        assertThat(StreamMath.longestTitle(List.of(CLEAN_CODE, tidyFirst)))
                .as("при равной длине остаётся то, что встретилось раньше").contains("Clean Code");
        assertThat(StreamMath.longestTitle(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 6 ★ · priceStats — минимум, максимум, среднее")
    void step06_priceStats() {
        PriceStats stats = StreamMath.priceStats(BOOKS);
        assertThat(stats.min()).isEqualTo(1500);
        assertThat(stats.max()).isEqualTo(4200);
        assertThat(stats.average()).isCloseTo(2850.0, within(1e-9));
        assertThat(StreamMath.priceStats(List.of())).as("для пустого каталога все значения нулевые")
                .isEqualTo(new PriceStats(0, 0, 0.0));
    }
}
