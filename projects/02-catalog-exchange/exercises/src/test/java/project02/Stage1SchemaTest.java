package project02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Приёмочные тесты этапа 1. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Этап 1 · Схема")
class Stage1SchemaTest {

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("1.1 · таблицы создаются, исходные данные загружаются, id выдаёт база")
    void tablesAndData() {
        assertThat(TestDb.rows("SELECT id, code, name, country FROM publishers ORDER BY id")).containsExactly(
                "1 | PH | Prentice Hall | USA",
                "2 | AW | Addison-Wesley | USA",
                "3 | ACE | Ace Books | null");
        assertThat(TestDb.rows("SELECT id, isbn, title, publisher_id, year, price_cents FROM books WHERE id = 1"))
                .containsExactly("1 | 9780132350884 | Clean Code | 1 | 2008 | 3500");
        assertThat(TestDb.single("SELECT COUNT(*) FROM books")).isEqualTo("5");
    }

    @Test
    @DisplayName("1.2 · publishers: код обязателен и уникален, название обязательно, страна — нет")
    void publisherConstraints() {
        assertThat(TestDb.isRejected("INSERT INTO publishers (code, name) VALUES ('PH', 'Another')"))
                .as("код PH уже есть").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO publishers (name) VALUES ('No Code')"))
                .as("без кода").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO publishers (code) VALUES ('NN')"))
                .as("без названия").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO publishers (code, name) VALUES ('ORLY', 'O''Reilly')"))
                .as("страна необязательна").isFalse();
    }

    @Test
    @DisplayName("1.3 · books: ISBN обязателен, уникален и состоит ровно из 13 цифр")
    void isbnConstraints() {
        String values = ", 'Some Book', 1, 2020, 1000)";
        String insert = "INSERT INTO books (isbn, title, publisher_id, year, price_cents) VALUES (";
        assertThat(TestDb.isRejected(insert + "'9780132350884'" + values)).as("такой ISBN уже есть").isTrue();
        assertThat(TestDb.isRejected(insert + "'12345'" + values)).as("слишком короткий").isTrue();
        assertThat(TestDb.isRejected(insert + "'978013235088X'" + values)).as("не только цифры").isTrue();
        assertThat(TestDb.isRejected(insert + "NULL" + values)).as("без ISBN").isTrue();
        assertThat(TestDb.isRejected(insert + "'9781492078005'" + values)).as("правильный ISBN").isFalse();
    }

    @Test
    @DisplayName("1.4 · books: издательство существует, название и год обязательны, цена не отрицательна")
    void bookConstraints() {
        String insert = "INSERT INTO books (isbn, title, publisher_id, year, price_cents) VALUES ";
        assertThat(TestDb.isRejected(insert + "('9781492078005', 'X', 99, 2020, 1000)"))
                .as("издательства 99 нет").isTrue();
        assertThat(TestDb.isRejected(insert + "('9781492078005', NULL, 1, 2020, 1000)"))
                .as("без названия").isTrue();
        assertThat(TestDb.isRejected(insert + "('9781492078005', 'X', 1, NULL, 1000)"))
                .as("без года").isTrue();
        assertThat(TestDb.isRejected(insert + "('9781492078005', 'X', 1, 2020, -1)"))
                .as("отрицательная цена").isTrue();
        assertThat(TestDb.isRejected(insert + "('9781492078005', 'X', 1, 2020, 0)"))
                .as("бесплатная книга допустима").isFalse();
    }

    @Test
    @DisplayName("1.5 · издательство с книгами нельзя удалить")
    void cannotDeletePublisherWithBooks() {
        assertThat(TestDb.isRejected("DELETE FROM publishers WHERE code = 'PH'")).isTrue();
    }
}
