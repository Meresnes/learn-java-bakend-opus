package course.ch05;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 4. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 4")
class JdbcBasicsTest {

    private Connection connection;

    @BeforeEach
    void openConnection() throws SQLException {
        TestDb.reset();
        connection = Db.connect();
    }

    @AfterEach
    void closeConnection() throws SQLException {
        connection.close();
    }

    @Test
    @DisplayName("Шаг 1 · countBooks возвращает число строк таблицы books")
    void step01_countBooks() throws SQLException {
        assertThat(JdbcBasics.countBooks(connection)).isEqualTo(7);
        TestDb.execute("INSERT INTO books (title, author_id, genre, year, price_cents) VALUES ('War and Peace', 6, 'FICTION', 1869, 2000)");
        assertThat(JdbcBasics.countBooks(connection)).as("после добавления книги").isEqualTo(8);
    }

    @Test
    @DisplayName("Шаг 2 · titlesByGenre возвращает названия книг жанра по алфавиту")
    void step02_titlesByGenre() throws SQLException {
        assertThat(JdbcBasics.titlesByGenre(connection, "FICTION")).containsExactly("Children of Dune", "Dune");
        assertThat(JdbcBasics.titlesByGenre(connection, "PROGRAMMING")).hasSize(3);
        assertThat(JdbcBasics.titlesByGenre(connection, "COMICS")).as("жанра нет — список пуст").isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · findBookById собирает объект Book из строки таблицы")
    void step03_findBookById() throws SQLException {
        assertThat(JdbcBasics.findBookById(connection, 3))
                .contains(new Book(3, "Dune", 3, "FICTION", 1965, 1500, 3));
        assertThat(JdbcBasics.findBookById(connection, 999)).as("книги нет — пустой Optional").isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · searchMembers ищет по части имени без учёта регистра")
    void step04_searchMembers() throws SQLException {
        assertThat(JdbcBasics.searchMembers(connection, "a")).containsExactly("Ann", "Dan", "Kate");
        assertThat(JdbcBasics.searchMembers(connection, "BO")).containsExactly("Bob");
    }

    @Test
    @DisplayName("Шаг 4 · searchMembers воспринимает ввод как текст, а не как часть запроса")
    void step04_searchMembersIsSafe() {
        assertThat(search("' OR '1'='1"))
                .as("такой строки нет ни в одном имени; запрос не должен вернуть всех читателей")
                .isEmpty();
        assertThat(search("O'Brien"))
                .as("апостроф в имени — обычный символ, а не причина ошибки")
                .isEmpty();
        search("'; DELETE FROM loans; --");
        assertThat(TestDb.single("SELECT COUNT(*) FROM loans"))
                .as("строка поиска не должна выполняться как команда SQL: выдачи обязаны уцелеть")
                .isEqualTo("8");
    }

    /** Поиск, который не роняет тест исключением: возвращает null, если метод упал. */
    private List<String> search(String namePart) {
        try {
            return JdbcBasics.searchMembers(connection, namePart);
        } catch (SQLException e) {
            return null;
        }
    }

    @Test
    @DisplayName("Шаг 5 · insertAuthor добавляет автора и возвращает выданный базой идентификатор")
    void step05_insertAuthor() throws SQLException {
        long id = JdbcBasics.insertAuthor(connection, "Kent Beck", "USA");
        assertThat(id).as("в таблице было 6 авторов").isEqualTo(7);
        assertThat(TestDb.rows("SELECT name, country FROM authors WHERE id = 7")).containsExactly("Kent Beck | USA");

        long second = JdbcBasics.insertAuthor(connection, "Anonymous", null);
        assertThat(second).isEqualTo(8);
        assertThat(TestDb.rows("SELECT name, country FROM authors WHERE id = 8"))
                .as("страна может быть не указана").containsExactly("Anonymous | null");
    }

    @Test
    @DisplayName("Шаг 6 · updatePrice меняет цену и сообщает, нашлась ли книга")
    void step06_updatePrice() throws SQLException {
        assertThat(JdbcBasics.updatePrice(connection, 1, 3700)).isTrue();
        assertThat(TestDb.single("SELECT price_cents FROM books WHERE id = 1")).isEqualTo("3700");
        assertThat(JdbcBasics.updatePrice(connection, 999, 100)).as("книги 999 нет").isFalse();
        assertThat(TestDb.single("SELECT price_cents FROM books WHERE id = 2")).as("другие книги не тронуты").isEqualTo("4200");
    }
}
