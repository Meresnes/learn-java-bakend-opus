package course.ch08;

import course.ch08.library.Author;
import course.ch08.library.AuthorRepository;
import course.ch08.library.Book;
import course.ch08.library.BookRepository;
import course.ch08.library.LibraryService;
import jakarta.persistence.EntityManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/**
 * Общая основа тестов главы 08. Этот файл менять не нужно.
 *
 * Перед каждым тестом база пересоздаётся: Flyway удаляет схему ch08, применяет все миграции
 * и заливает тестовые данные (src/test/resources/db/testdata/afterMigrate.sql).
 * Нужен запущенный PostgreSQL: docker compose up -d
 */
@SpringBootTest(properties = {
        "spring.flyway.clean-disabled=false",
        "spring.flyway.locations=classpath:db/migration,classpath:db/testdata",
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
abstract class JpaTestBase {

    @Autowired
    protected Flyway flyway;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected EntityManager em;

    @Autowired
    protected TransactionTemplate tx;

    // Бины, которые появляются только после того, как ты их сделаешь.
    // ObjectProvider позволяет тестам остальных шагов работать, пока их ещё нет.
    @Autowired
    private ObjectProvider<AuthorRepository> authorRepository;

    @Autowired
    private ObjectProvider<BookRepository> bookRepository;

    @Autowired
    private ObjectProvider<LibraryService> libraryService;

    @BeforeEach
    void recreateDatabase() {
        flyway.clean();
        flyway.migrate();
    }

    protected AuthorRepository authors() {
        return bean(authorRepository::getIfAvailable, "AuthorRepository (урок 1, шаг 2)");
    }

    @SuppressWarnings("unchecked")
    protected JpaRepository<Author, Long> authorCrud() {
        Object repository = authors();
        if (!(repository instanceof JpaRepository<?, ?>)) {
            throw new AssertionError("AuthorRepository должен уметь стандартные операции CRUD (урок 1, шаг 2)");
        }
        return (JpaRepository<Author, Long>) repository;
    }

    protected BookRepository books() {
        return bean(bookRepository::getIfAvailable, "BookRepository (урок 2, шаг 2)");
    }

    @SuppressWarnings("unchecked")
    protected JpaRepository<Book, Long> bookCrud() {
        Object repository = books();
        if (!(repository instanceof JpaRepository<?, ?>)) {
            throw new AssertionError("BookRepository должен уметь стандартные операции CRUD (урок 2, шаг 2)");
        }
        return (JpaRepository<Book, Long>) repository;
    }

    protected LibraryService service() {
        return bean(libraryService::getIfAvailable, "LibraryService (урок 3, шаг 2)");
    }

    /** Выполняет код в транзакции: внутри можно обращаться к ленивым связям. */
    protected <T> T inTransaction(Supplier<T> action) {
        return tx.execute(status -> action.get());
    }

    private static <T> T bean(Supplier<T> lookup, String description) {
        T bean = lookup.get();
        if (bean == null) {
            throw new AssertionError("В контейнере нет бина " + description);
        }
        return bean;
    }
}
