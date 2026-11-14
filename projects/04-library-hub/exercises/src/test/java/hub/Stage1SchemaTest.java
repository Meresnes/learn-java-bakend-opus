package hub;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 1. Этот файл менять не нужно. */
@DisplayName("Этап 1 · Схема и сущности")
class Stage1SchemaTest extends HubTestBase {

    @Autowired
    private EntityManagerFactory emf;

    private Map<String, String> columns(String table) {
        return jdbc.queryForList("""
                        SELECT column_name, data_type FROM information_schema.columns
                        WHERE table_schema = 'public' AND table_name = ?""", table).stream()
                .collect(Collectors.toMap(r -> (String) r.get("column_name"), r -> (String) r.get("data_type")));
    }

    @Test
    @DisplayName("1.1 · таблицы и колонки как в SPEC.md")
    void tables() {
        assertThat(columns("users")).containsEntry("id", "bigint").containsEntry("username", "character varying")
                .containsEntry("password_hash", "character varying").containsEntry("role", "character varying")
                .containsKey("created_at");
        assertThat(columns("authors")).containsEntry("id", "bigint").containsEntry("name", "character varying");
        assertThat(columns("books")).containsEntry("id", "bigint").containsEntry("isbn", "character varying")
                .containsEntry("title", "character varying").containsEntry("published_year", "integer")
                .containsEntry("total_copies", "integer");
        assertThat(columns("book_authors")).containsEntry("book_id", "bigint").containsEntry("author_id", "bigint");
        assertThat(columns("loans")).containsEntry("id", "bigint").containsEntry("user_id", "bigint")
                .containsEntry("book_id", "bigint").containsEntry("borrowed_on", "date")
                .containsEntry("due_on", "date").containsEntry("returned_on", "date");
    }

    @Test
    @DisplayName("1.2 · ограничения: уникальность, формат ISBN, роли, неотрицательные экземпляры")
    void constraints() {
        long herbert = insertAuthor("Frank Herbert");
        assertThatThrownBy(() -> insertAuthor("Frank Herbert")).as("повтор имени автора").isInstanceOf(DataAccessException.class);
        insertBook("9780441013593", "Dune", 1965, 2, herbert);
        assertThatThrownBy(() -> insertBook("9780441013593", "Copy", 1965, 1))
                .as("повтор ISBN").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertBook("12345", "Short ISBN", 2000, 1))
                .as("ISBN не из 13 цифр").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertBook("978044101359X", "Letter in ISBN", 2000, 1))
                .as("буква в ISBN").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertBook("9780000000001", "Negative", 2000, -1))
                .as("отрицательное число экземпляров").isInstanceOf(DataAccessException.class);
        jdbc.update("INSERT INTO users (username, password_hash, role) VALUES ('reader', 'x', 'USER')");
        assertThatThrownBy(() -> jdbc.update("INSERT INTO users (username, password_hash, role) VALUES ('reader', 'y', 'USER')"))
                .as("повтор имени пользователя").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO users (username, password_hash, role) VALUES ('boss', 'x', 'ROOT')"))
                .as("неизвестная роль").isInstanceOf(DataAccessException.class);
    }

    @Test
    @DisplayName("1.3 · связи: автора с книгами не удалить; книга удаляется вместе со связями; одна активная выдача книги на читателя")
    void relations() {
        long herbert = insertAuthor("Frank Herbert");
        long dune = insertBook("9780441013593", "Dune", 1965, 2, herbert);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM authors WHERE id = ?", herbert))
                .as("у автора есть книги").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO book_authors (book_id, author_id) VALUES (?, 999)", dune))
                .as("связь с несуществующим автором").isInstanceOf(DataAccessException.class);

        jdbc.update("INSERT INTO users (username, password_hash, role) VALUES ('reader', 'x', 'USER')");
        insertLoan("reader", dune, TODAY, TODAY.plusDays(14), null);
        assertThatThrownBy(() -> insertLoan("reader", dune, TODAY, TODAY.plusDays(14), null))
                .as("вторая активная выдача той же книги тому же читателю").isInstanceOf(DataAccessException.class);
        insertLoan("reader", dune, TODAY.minusDays(30), TODAY.minusDays(16), TODAY.minusDays(20));
        assertThat(count("loans")).as("возвращённых выдач той же книги может быть сколько угодно").isEqualTo(2);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM books WHERE id = ?", dune))
                .as("у книги есть выдачи").isInstanceOf(DataAccessException.class);

        long other = insertBook("9780132350884", "Clean Code", 2008, 1, herbert);
        jdbc.update("DELETE FROM books WHERE id = ?", other);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM book_authors WHERE book_id = ?", Integer.class, other))
                .as("связи удалённой книги с авторами удаляются вместе с ней").isZero();
    }

    @Test
    @DisplayName("1.4 · сущности JPA для users, authors, books, loans совпадают со схемой")
    void entities() {
        Set<String> tables = new HashSet<>();
        emf.unwrap(SessionFactoryImplementor.class).getMappingMetamodel().forEachEntityDescriptor(persister -> {
            if (persister instanceof AbstractEntityPersister entity) {
                tables.add(entity.getTableName().replace("public.", ""));
            }
        });
        assertThat(tables).as("таблицы, у которых есть сущности").contains("users", "authors", "books", "loans");
    }
}
