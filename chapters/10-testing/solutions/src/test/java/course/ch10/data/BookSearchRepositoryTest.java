package course.ch10.data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Урок 4, шаг 1. Запрос репозитория на настоящем PostgreSQL в контейнере. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class BookSearchRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private BookJpaRepository repository;

    @BeforeEach
    void books() {
        repository.saveAll(List.of(
                new BookEntity("Dune", "Frank Herbert", 1965, 2),
                new BookEntity("Dune Messiah", "Frank Herbert", 1969, 0),
                new BookEntity("Children of DUNE", "Frank Herbert", 1976, 1),
                new BookEntity("Clean Code", "Robert Martin", 2008, 3)));
    }

    @Test
    void findsAvailableBooksIgnoringCase() {
        assertThat(repository.searchAvailable("dune"))
                .extracting(BookEntity::getTitle)
                .containsExactly("Children of DUNE", "Dune");
    }

    @Test
    void booksWithoutCopiesAreNotFound() {
        assertThat(repository.searchAvailable("Messiah")).isEmpty();
    }
}
