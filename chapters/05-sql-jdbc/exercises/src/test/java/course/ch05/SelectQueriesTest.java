package course.ch05;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 1. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 1")
class SelectQueriesTest {

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("Шаг 1 · названия всех книг по алфавиту")
    void step01_allBookTitles() {
        assertThat(TestDb.rows(SelectQueries.allBookTitles())).containsExactly(
                "Children of Dune", "Clean Architecture", "Clean Code", "Dune", "Effective Java", "SPQR", "Sapiens");
    }

    @Test
    @DisplayName("Шаг 2 · книги дешевле 30 рублей: название и цена, от дешёвых к дорогим")
    void step02_cheapBooks() {
        assertThat(TestDb.rows(SelectQueries.cheapBooks()))
                .as("две колонки: название и цена в копейках; при равной цене — по названию")
                .containsExactly("Children of Dune | 1500", "Dune | 1500", "Sapiens | 2500", "SPQR | 2800");
    }

    @Test
    @DisplayName("Шаг 3 · книги по программированию после 2010 года: название и год")
    void step03_recentProgrammingBooks() {
        assertThat(TestDb.rows(SelectQueries.recentProgrammingBooks()))
                .containsExactly("Clean Architecture | 2017", "Effective Java | 2018");
    }

    @Test
    @DisplayName("Шаг 4 · книги со словом dune в названии, регистр не важен")
    void step04_booksAboutDune() {
        assertThat(TestDb.rows(SelectQueries.booksAboutDune())).containsExactly("Children of Dune", "Dune");
    }

    @Test
    @DisplayName("Шаг 5 · читатели без города")
    void step05_membersWithoutCity() {
        assertThat(TestDb.rows(SelectQueries.membersWithoutCity()))
                .as("сравнение с NULL через знак равенства не работает")
                .containsExactly("Dan");
    }

    @Test
    @DisplayName("Шаг 6 · три самые дорогие книги: название и цена")
    void step06_threeMostExpensive() {
        assertThat(TestDb.rows(SelectQueries.threeMostExpensive()))
                .containsExactly("Effective Java | 4200", "Clean Architecture | 3900", "Clean Code | 3500");
    }
}
