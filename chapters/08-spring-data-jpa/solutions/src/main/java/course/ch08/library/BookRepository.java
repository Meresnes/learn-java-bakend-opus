package course.ch08.library;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** ЭТАЛОН к уроку 2 и уроку 3, шаг 4. */
public interface BookRepository extends JpaRepository<Book, Long> {

    // Урок 2, шаг 2
    List<Book> findByGenreOrderByTitle(Genre genre);

    List<Book> findByAuthorNameOrderByTitle(String authorName);

    List<Book> findByPriceCentsLessThanOrderByPriceCentsAscTitleAsc(long maxPriceCents);

    // Урок 2, шаг 3
    @Query("select b from Book b where b.author.country = :country order by b.title")
    List<Book> booksOfCountry(@Param("country") String country);

    @Query("""
            select new course.ch08.library.GenreStats(b.genre, count(b), avg(b.priceCents))
            from Book b
            group by b.genre
            order by b.genre
            """)
    List<GenreStats> genreStats();

    // Урок 2, шаг 4
    Page<Book> findByGenre(Genre genre, Pageable pageable);

    // Урок 3, шаг 4
    @Query("select b from Book b join fetch b.author order by b.title")
    List<Book> findAllWithAuthor();
}
