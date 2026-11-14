package hub.report;

import hub.loan.Loan;
import hub.loan.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Отчёты на Stream API (этап 7). Доступ — только ADMIN (правило в SecurityConfig). */
@Service
@Transactional(readOnly = true)
public class ReportService {

    public record TopBook(long bookId, String title, long loans) {
    }

    public record OverdueLoan(long loanId, String username, String bookTitle, LocalDate dueOn, long daysOverdue) {
    }

    private final LoanRepository loans;
    private final Clock clock;

    public ReportService(LoanRepository loans, Clock clock) {
        this.loans = loans;
        this.clock = clock;
    }

    public List<TopBook> topBooks(int limit) {
        Map<Long, List<Loan>> byBook = loans.findAllWithDetails().stream()
                .collect(Collectors.groupingBy(loan -> loan.getBook().getId()));
        return byBook.values().stream()
                .map(bookLoans -> new TopBook(bookLoans.get(0).getBook().getId(),
                        bookLoans.get(0).getBook().getTitle(), bookLoans.size()))
                .sorted(Comparator.comparingLong(TopBook::loans).reversed().thenComparing(TopBook::title))
                .limit(limit)
                .toList();
    }

    public List<OverdueLoan> overdue() {
        LocalDate today = LocalDate.now(clock);
        return loans.findAllWithDetails().stream()
                .filter(loan -> loan.isOverdue(today))
                .map(loan -> new OverdueLoan(loan.getId(), loan.getUser().getUsername(), loan.getBook().getTitle(),
                        loan.getDueOn(), ChronoUnit.DAYS.between(loan.getDueOn(), today)))
                .sorted(Comparator.comparingLong(OverdueLoan::daysOverdue).reversed()
                        .thenComparing(OverdueLoan::loanId))
                .toList();
    }
}
