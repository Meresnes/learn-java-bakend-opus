package hub.author;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    List<Author> findAllByOrderByNameAsc();

    Optional<Author> findByName(String name);

    boolean existsByName(String name);

    List<Author> findByNameIn(Collection<String> names);

    /** Есть ли у автора книги (связи хранятся в book_authors). */
    @Query(value = "SELECT EXISTS (SELECT 1 FROM book_authors WHERE author_id = :id)", nativeQuery = true)
    boolean hasBooks(long id);
}
