package hub.loan;

import hub.book.Book;
import hub.book.BookRepository;
import hub.common.Errors;
import hub.config.AppProperties;
import hub.loan.LoanDtos.LoanResponse;
import hub.user.Role;
import hub.user.User;
import hub.user.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Выдачи (этап 5). */
@Service
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository loans;
    private final BookRepository books;
    private final UserRepository users;
    private final AppProperties properties;
    private final Clock clock;

    public LoanService(LoanRepository loans, BookRepository books, UserRepository users,
                       AppProperties properties, Clock clock) {
        this.loans = loans;
        this.books = books;
        this.users = users;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public LoanResponse borrow(String username, long bookId) {
        User user = user(username);
        Book book = books.findForUpdate(bookId).orElseThrow(() -> Errors.notFound("Book", bookId));
        if (loans.existsByUserIdAndBookIdAndReturnedOnIsNull(user.getId(), bookId)) {
            throw new Errors.Conflict("You already have book " + bookId);
        }
        int limit = properties.loans().maxActive();
        if (loans.countByUserIdAndReturnedOnIsNull(user.getId()) >= limit) {
            throw new Errors.Conflict("Loan limit reached: " + limit + " books");
        }
        if (loans.countByBookIdAndReturnedOnIsNull(bookId) >= book.getTotalCopies()) {
            throw new Errors.Conflict("No free copies of book " + bookId);
        }
        LocalDate today = today();
        Loan loan = loans.save(new Loan(user, book, today, today.plusDays(properties.loans().days())));
        return LoanResponse.of(loan, today);
    }

    @Transactional
    public LoanResponse returnBook(String username, long loanId) {
        Loan loan = loans.findWithDetails(loanId).orElseThrow(() -> Errors.notFound("Loan", loanId));
        User user = user(username);
        if (!loan.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Loan " + loanId + " belongs to another user");
        }
        if (!loan.isActive()) {
            throw new Errors.Conflict("Loan " + loanId + " is already returned");
        }
        loan.returnOn(today());
        return LoanResponse.of(loan, today());
    }

    public List<LoanResponse> my(String username) {
        LocalDate today = today();
        return loans.findByUserIdOrderByBorrowedOnDescIdDesc(user(username).getId()).stream()
                .map(loan -> LoanResponse.of(loan, today))
                .toList();
    }

    private User user(String username) {
        return users.findByUsername(username).orElseThrow(() -> new Errors.NotFound("User " + username + " not found"));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
