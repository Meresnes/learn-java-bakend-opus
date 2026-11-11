package course.ch03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static course.ch03.Fixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Проверки урока 4. Этот файл менять не нужно. */
@DisplayName("Урок 4")
class CollectingTest {

    @Test
    @DisplayName("Шаг 1 · catalogLine склеивает «Название (год)» через «; »")
    void step01_catalogLine() {
        assertThat(Collecting.catalogLine(List.of(CLEAN_CODE, DUNE, SAPIENS)))
                .isEqualTo("Clean Code (2008); Dune (1965); Sapiens (2011)");
        assertThat(Collecting.catalogLine(List.of(DUNE))).as("одна книга — без разделителя").isEqualTo("Dune (1965)");
        assertThat(Collecting.catalogLine(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · titlesByGenre группирует названия по жанрам")
    void step02_titlesByGenre() {
        Map<Genre, List<String>> result = Collecting.titlesByGenre(BOOKS);
        assertThat(result).containsOnlyKeys(Genre.PROGRAMMING, Genre.FICTION, Genre.SCIENCE);
        assertThat(result.get(Genre.PROGRAMMING)).containsExactly("Clean Code", "Effective Java", "Clean Architecture");
        assertThat(result.get(Genre.FICTION)).containsExactly("Dune", "Children of Dune");
        assertThat(result.get(Genre.SCIENCE)).containsExactly("Sapiens");
    }

    @Test
    @DisplayName("Шаг 3 · countByAuthor считает книги каждого автора")
    void step03_countByAuthor() {
        assertThat(Collecting.countByAuthor(BOOKS)).containsExactlyInAnyOrderEntriesOf(Map.of(
                "Robert Martin", 2L, "Joshua Bloch", 1L, "Frank Herbert", 2L, "Yuval Harari", 1L));
        assertThat(Collecting.countByAuthor(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · cheapestPriceByAuthor — минимальная цена у автора")
    void step04_cheapestPriceByAuthor() {
        assertThat(Collecting.cheapestPriceByAuthor(BOOKS))
                .as("у автора с несколькими книгами берётся меньшая цена")
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "Robert Martin", 3500L, "Joshua Bloch", 4200L, "Frank Herbert", 1500L, "Yuval Harari", 2500L));
    }

    @Test
    @DisplayName("Шаг 5 · splitByPrice делит книги на дорогие (true) и дешёвые (false)")
    void step05_splitByPrice() {
        Map<Boolean, List<String>> result = Collecting.splitByPrice(BOOKS, 3500);
        assertThat(result.get(true)).as("цена не меньше порога")
                .containsExactly("Clean Code", "Effective Java", "Clean Architecture");
        assertThat(result.get(false)).containsExactly("Dune", "Sapiens", "Children of Dune");
        assertThat(Collecting.splitByPrice(List.of(), 100))
                .as("оба ключа есть всегда, даже для пустого каталога")
                .containsOnlyKeys(true, false);
    }

    @Test
    @DisplayName("Шаг 6 · averageRatingByGenre — средний рейтинг, жанры в порядке объявления")
    void step06_averageRatingByGenre() {
        Map<Genre, Double> result = Collecting.averageRatingByGenre(BOOKS);
        assertThat(result.keySet()).as("порядок ключей: как в enum Genre")
                .containsExactly(Genre.PROGRAMMING, Genre.FICTION, Genre.SCIENCE);
        assertThat(result.get(Genre.PROGRAMMING)).isCloseTo((4.4 + 4.7 + 4.2) / 3, within(1e-9));
        assertThat(result.get(Genre.FICTION)).isCloseTo(4.1, within(1e-9));
        assertThat(result.get(Genre.SCIENCE)).isCloseTo(4.4, within(1e-9));
    }

    @Test
    @DisplayName("Шаг 7 ★ · topAuthor — больше всех книг, при равенстве по алфавиту")
    void step07_topAuthor() {
        assertThat(Collecting.topAuthor(BOOKS))
                .as("у Frank Herbert и Robert Martin по 2 книги, Frank раньше по алфавиту")
                .contains("Frank Herbert");
        assertThat(Collecting.topAuthor(List.of(SAPIENS, CLEAN_CODE, CLEAN_ARCH))).contains("Robert Martin");
        assertThat(Collecting.topAuthor(List.of())).isEmpty();
    }
}
