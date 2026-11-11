package project01;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** ЭТАЛОН, этапы 3 и 4. */
public class Reports {

    private static final Comparator<Stat> BY_COUNT_DESC_THEN_NAME =
            Comparator.comparingLong(Stat::count).reversed().thenComparing(Stat::name);

    private final Library library;
    private final Map<String, Book> booksById;
    private final Map<String, Member> membersById;

    public Reports(Library library) {
        this.library = library;
        this.booksById = library.books().stream().collect(Collectors.toMap(Book::id, Function.identity()));
        this.membersById = library.members().stream().collect(Collectors.toMap(Member::id, Function.identity()));
        for (Loan loan : library.loans()) {
            if (!booksById.containsKey(loan.bookId())) {
                throw new DataException("Loan refers to unknown book: " + loan.bookId());
            }
            if (!membersById.containsKey(loan.memberId())) {
                throw new DataException("Loan refers to unknown member: " + loan.memberId());
            }
        }
    }

    // ЭТАП 3
    public List<Stat> topBooks(int n) {
        return library.loans().stream()
                .collect(Collectors.groupingBy(Loan::bookId, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new Stat(booksById.get(e.getKey()).title(), e.getValue()))
                .sorted(BY_COUNT_DESC_THEN_NAME)
                .limit(n)
                .toList();
    }

    // ЭТАП 3
    public Map<Genre, Long> loansByGenre() {
        Map<Genre, Long> result = new EnumMap<>(Genre.class);   // ключи в порядке объявления enum
        for (Genre genre : Genre.values()) {
            result.put(genre, 0L);                              // жанры без выдач тоже нужны в отчёте
        }
        for (Loan loan : library.loans()) {
            result.merge(booksById.get(loan.bookId()).genre(), 1L, Long::sum);
        }
        return result;
    }

    // ЭТАП 4
    public List<Stat> mostActiveMembers(int n) {
        return library.loans().stream()
                .collect(Collectors.groupingBy(Loan::memberId, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new Stat(membersById.get(e.getKey()).name(), e.getValue()))
                .sorted(BY_COUNT_DESC_THEN_NAME)
                .limit(n)
                .toList();
    }

    // ЭТАП 4
    public List<OverdueLoan> overdue(LocalDate today, int maxDays) {
        return library.loans().stream()
                .filter(Loan::isActive)
                .filter(loan -> ChronoUnit.DAYS.between(loan.borrowedOn(), today) > maxDays)
                .map(loan -> new OverdueLoan(
                        membersById.get(loan.memberId()).name(),
                        booksById.get(loan.bookId()).title(),
                        ChronoUnit.DAYS.between(loan.borrowedOn(), today) - maxDays))
                .sorted(Comparator.comparingLong(OverdueLoan::daysOverdue).reversed()
                        .thenComparing(OverdueLoan::memberName)
                        .thenComparing(OverdueLoan::bookTitle))
                .toList();
    }

    // ЭТАП 4
    public List<String> neverBorrowed() {
        Set<String> borrowedIds = library.loans().stream()
                .map(Loan::bookId)
                .collect(Collectors.toSet());
        return library.books().stream()
                .filter(book -> !borrowedIds.contains(book.id()))
                .map(Book::title)
                .sorted()
                .toList();
    }
}
