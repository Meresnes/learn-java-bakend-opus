package course.ch03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static course.ch03.Fixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 2. Этот файл менять не нужно. */
@DisplayName("Урок 2")
class StreamBasicsTest {

    @Test
    @DisplayName("Шаг 1 · titles возвращает названия в порядке каталога")
    void step01_titles() {
        assertThat(StreamBasics.titles(BOOKS)).containsExactly(
                "Clean Code", "Effective Java", "Dune", "Clean Architecture", "Sapiens", "Children of Dune");
        assertThat(StreamBasics.titles(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · titlesCheaperThan — только дешевле порога, по алфавиту")
    void step02_titlesCheaperThan() {
        assertThat(StreamBasics.titlesCheaperThan(BOOKS, 3000))
                .containsExactly("Children of Dune", "Dune", "Sapiens");
        assertThat(StreamBasics.titlesCheaperThan(BOOKS, 1500))
                .as("цена, равная порогу, — не дешевле").isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · topRated — лучшие по рейтингу, при равенстве по названию")
    void step03_topRated() {
        assertThat(StreamBasics.topRated(BOOKS, 3))
                .as("4.7, затем две книги с 4.4 по алфавиту")
                .containsExactly(EFFECTIVE_JAVA, CLEAN_CODE, SAPIENS);
        assertThat(StreamBasics.topRated(BOOKS, 100)).as("n больше размера каталога — все книги").hasSize(6);
        assertThat(StreamBasics.topRated(BOOKS, 0)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · allTags — уникальные теги по алфавиту")
    void step04_allTags() {
        assertThat(StreamBasics.allTags(BOOKS))
                .containsExactly("architecture", "classic", "craft", "history", "java", "scifi");
    }

    @Test
    @DisplayName("Шаг 5 · hasBookBy — поиск автора без учёта регистра")
    void step05_hasBookBy() {
        assertThat(StreamBasics.hasBookBy(BOOKS, "frank herbert")).isTrue();
        assertThat(StreamBasics.hasBookBy(BOOKS, "Stephen King")).isFalse();
        assertThat(StreamBasics.hasBookBy(List.of(), "Frank Herbert")).isFalse();
    }

    @Test
    @DisplayName("Шаг 5 · firstOfGenre — первая книга жанра или пусто")
    void step05_firstOfGenre() {
        assertThat(StreamBasics.firstOfGenre(BOOKS, Genre.FICTION)).contains(DUNE);
        assertThat(StreamBasics.firstOfGenre(BOOKS, Genre.HISTORY)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 6 · genreSummary работает без IllegalStateException")
    void step06_genreSummary() {
        assertThat(StreamBasics.genreSummary(BOOKS, Genre.PROGRAMMING))
                .isEqualTo("3 books: Clean Code, Effective Java, Clean Architecture");
        assertThat(StreamBasics.genreSummary(BOOKS, Genre.HISTORY)).isEqualTo("0 books: ");
    }
}
