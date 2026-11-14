package hub.book;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    boolean existsByIsbn(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByIsbnIn(Collection<String> isbns);

    List<Book> findAllByOrderByIsbnAsc();

    /** Книга с блокировкой строки до конца транзакции: две одновременные выдачи последнего экземпляра не пройдут обе. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findForUpdate(long id);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM loans WHERE book_id = :id)", nativeQuery = true)
    boolean hasLoans(long id);
}
