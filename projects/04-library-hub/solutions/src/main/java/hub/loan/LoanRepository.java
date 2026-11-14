package hub.loan;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByUserIdAndReturnedOnIsNull(long userId);

    long countByBookIdAndReturnedOnIsNull(long bookId);

    boolean existsByUserIdAndBookIdAndReturnedOnIsNull(long userId, long bookId);

    @EntityGraph(attributePaths = {"book", "user"})
    List<Loan> findByUserIdOrderByBorrowedOnDescIdDesc(long userId);

    @EntityGraph(attributePaths = {"book", "user"})
    @Query("select l from Loan l where l.id = :id")
    Optional<Loan> findWithDetails(long id);

    /** Все выдачи с книгами и читателями — для отчётов. */
    @EntityGraph(attributePaths = {"book", "user"})
    @Query("select l from Loan l")
    List<Loan> findAllWithDetails();
}
