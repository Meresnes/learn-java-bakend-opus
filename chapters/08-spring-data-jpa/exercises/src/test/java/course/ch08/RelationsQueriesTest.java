package course.ch08;

import course.ch08.library.Author;
import course.ch08.library.Book;
import course.ch08.library.Genre;
import course.ch08.library.GenreStats;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Проверки урока 2. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 2")
class RelationsQueriesTest extends JpaTestBase {

    @Test
    @DisplayName("Шаг 1 · Book — сущность со связью с автором; автор загружается лениво")
    void step01_mapping() {
        inTransaction(() -> {
            Book dune = em.find(Book.class, 3L);
            assertThat(dune.getTitle()).isEqualTo("Dune");
            assertThat(dune.getGenre()).isEqualTo(Genre.FICTION);
            assertThat(dune.getYear()).isEqualTo(1965);
            assertThat(dune.getPriceCents()).isEqualTo(1500);
            assertThat(Hibernate.isInitialized(dune.getAuthor()))
                    .as("автор не должен загружаться вместе с книгой, пока к нему не обратились")
                    .isFalse();
            assertThat(dune.getAuthor().getName()).isEqualTo("Frank Herbert");

            Author herbert = em.find(Author.class, 3L);
            assertThat(herbert.getBooks()).extracting(Book::getTitle)
                    .containsExactlyInAnyOrder("Dune", "Children of Dune");
            return null;
        });
        Integer saved = inTransaction(() -> {
            Author tolstoy = em.find(Author.class, 5L);
            Book book = new Book("War and Peace", Genre.FICTION, 1869, 2000, tolstoy);
            em.persist(book);
            return 1;
        });
        assertThat(jdbc.queryForObject("select genre from books where title = 'War and Peace'", String.class))
                .as("жанр хранится в базе своим именем").isEqualTo("FICTION");
        assertThat(jdbc.queryForObject("select author_id from books where title = 'War and Peace'", Long.class))
                .isEqualTo(5L);
    }

    @Test
    @DisplayName("Шаг 2 · BookRepository: CRUD и производные запросы")
    void step02_derived() {
        assertThat(bookCrud().count()).isEqualTo(6);
        assertThat(books().findByGenreOrderByTitle(Genre.PROGRAMMING)).extracting(Book::getTitle)
                .containsExactly("Clean Architecture", "Clean Code", "Effective Java");
        assertThat(books().findByAuthorNameOrderByTitle("Frank Herbert")).extracting(Book::getTitle)
                .containsExactly("Children of Dune", "Dune");
        assertThat(books().findByPriceCentsLessThanOrderByPriceCentsAscTitleAsc(3000)).extracting(Book::getTitle)
                .containsExactly("Children of Dune", "Dune", "Sapiens");
    }

    @Test
    @DisplayName("Шаг 3 · запросы JPQL")
    void step03_jpql() {
        assertThat(books().booksOfCountry("USA")).extracting(Book::getTitle)
                .containsExactly("Children of Dune", "Clean Architecture", "Clean Code", "Dune", "Effective Java");
        assertThat(books().booksOfCountry("Russia")).isEmpty();

        List<GenreStats> stats = books().genreStats();
        assertThat(stats).extracting(GenreStats::genre)
                .containsExactly(Genre.FICTION, Genre.PROGRAMMING, Genre.SCIENCE);
        assertThat(stats.get(1).books()).isEqualTo(3);
        assertThat(stats.get(1).averagePriceCents()).isCloseTo(3866.67, within(0.01));
        assertThat(stats.get(0).averagePriceCents()).isCloseTo(1500.0, within(0.01));
    }

    @Test
    @DisplayName("Шаг 4 · постраничный вывод")
    void step04_paging() {
        Page<Book> first = books().findByGenre(Genre.PROGRAMMING, PageRequest.of(0, 2, Sort.by("title")));
        assertThat(first.getContent()).extracting(Book::getTitle).containsExactly("Clean Architecture", "Clean Code");
        assertThat(first.getTotalElements()).isEqualTo(3);
        assertThat(first.getTotalPages()).isEqualTo(2);
        assertThat(first.hasNext()).isTrue();

        Page<Book> second = books().findByGenre(Genre.PROGRAMMING, PageRequest.of(1, 2, Sort.by("title")));
        assertThat(second.getContent()).extracting(Book::getTitle).containsExactly("Effective Java");
        assertThat(second.hasNext()).isFalse();
    }
}
