package project02;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

/**
 * МИНИ-ПРОЕКТ 2, ЭТАП 2. DAO издательств на JDBC.
 *
 * Описание этапа: projects/02-catalog-exchange/README.md → «Этап 2»
 * Проверка:       ./gradlew :p02-catalog-exchange:test --tests "*Stage2*"
 *
 * Что делает каждый метод, описано в интерфейсе PublisherDao (папка shared).
 * Вспомогательные методы добавляй сам.
 */
public class JdbcPublisherDao implements PublisherDao {

    private final DataSource dataSource;

    public JdbcPublisherDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 2. findById — издательство по идентификатору.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Optional<Publisher> findById(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 2. findByCode — издательство по коду.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Optional<Publisher> findByCode(String code) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 2. findAll — все издательства, по коду.
    // ════════════════════════════════════════════════════════════════
    @Override
    public List<Publisher> findAll() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 2. save — сохранить новое издательство.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Publisher save(Publisher publisher) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 2. update — обновить издательство.
    // ════════════════════════════════════════════════════════════════
    @Override
    public boolean update(Publisher publisher) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 2. deleteById — удалить издательство.
    // ════════════════════════════════════════════════════════════════
    @Override
    public boolean deleteById(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 2 ещё не сделан");
    }
}
