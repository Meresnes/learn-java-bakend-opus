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

/** Урок 4, шаг 2. Производный запрос: отбор и порядок. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class BookAuthorRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private BookJpaRepository repository;

    @BeforeEach
    void books() {
        repository.saveAll(List.of(
                new BookEntity("Children of Dune", "Frank Herbert", 1976, 1),
                new BookEntity("Dune", "Frank Herbert", 1965, 2),
                new BookEntity("Clean Code", "Robert Martin", 2008, 3),
                new BookEntity("Dune Messiah", "Frank Herbert", 1969, 0)));
    }

    @Test
    void booksOfAuthorFromOldestToNewest() {
        assertThat(repository.findByAuthorOrderByPublishedYearAsc("Frank Herbert"))
                .extracting(BookEntity::getPublishedYear)
                .containsExactly(1965, 1969, 1976);
    }

    @Test
    void unknownAuthorHasNoBooks() {
        assertThat(repository.findByAuthorOrderByPublishedYearAsc("Nobody")).isEmpty();
    }
}
