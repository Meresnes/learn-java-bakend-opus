package hub.loan;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class LoanDtos {

    public record BorrowRequest(@NotNull Long bookId) {
    }

    public record LoanResponse(long id, long bookId, String bookTitle, String username,
                               LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn, boolean overdue) {

        static LoanResponse of(Loan loan, LocalDate today) {
            return new LoanResponse(loan.getId(), loan.getBook().getId(), loan.getBook().getTitle(),
                    loan.getUser().getUsername(), loan.getBorrowedOn(), loan.getDueOn(), loan.getReturnedOn(),
                    loan.isOverdue(today));
        }
    }

    private LoanDtos() {
    }
}
