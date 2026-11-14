package project02;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

/**
 * МИНИ-ПРОЕКТ 2, ЭТАП 3. DAO книг на JDBC.
 *
 * Описание этапа: projects/02-catalog-exchange/README.md → «Этап 3»
 * Проверка:       ./gradlew :p02-catalog-exchange:test --tests "*Stage3*"
 *
 * Что делает каждый метод, описано в интерфейсе BookDao (папка shared).
 * Вспомогательные методы добавляй сам.
 */
public class JdbcBookDao implements BookDao {

    private final DataSource dataSource;

    public JdbcBookDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. findByIsbn — книга по ISBN.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Optional<Book> findByIsbn(String isbn) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. findAll — все книги, по названию.
    // ════════════════════════════════════════════════════════════════
    @Override
    public List<Book> findAll() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. findByPublisher — книги издательства.
    // ════════════════════════════════════════════════════════════════
    @Override
    public List<Book> findByPublisher(long publisherId) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. save — сохранить новую книгу.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Book save(Book book) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. update — обновить книгу.
    // ════════════════════════════════════════════════════════════════
    @Override
    public boolean update(Book book) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. deleteByIsbn — удалить книгу по ISBN.
    // ════════════════════════════════════════════════════════════════
    @Override
    public boolean deleteByIsbn(String isbn) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }
}
