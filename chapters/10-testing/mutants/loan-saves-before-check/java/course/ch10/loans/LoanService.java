package course.ch10.loans;

import java.time.Clock;
import java.time.LocalDate;
import java.util.NoSuchElementException;

/**
 * Готовый код урока 2. Выдача книг. Тесты к нему пишешь ты.
 *
 * {@link #borrow(long, long)}:
 * <ul>
 *   <li>книги нет в каталоге — {@link NoSuchElementException}, ничего не сохраняется;</li>
 *   <li>свободных экземпляров нет — {@link IllegalStateException}, ничего не сохраняется, уведомления нет;</li>
 *   <li>иначе: в каталоге у книги становится на один свободный экземпляр меньше; сохраняется новая выдача
 *       (книга, читатель, срок — {@value #LOAN_DAYS} дней от сегодняшней даты, статус ACTIVE);
 *       читатель получает уведомление с названием книги и сроком; метод возвращает сохранённую выдачу.</li>
 * </ul>
 * Сегодняшняя дата берётся из {@link Clock}: в тестах можно подставить фиксированную.
 */
public class LoanService {

    public static final int LOAN_DAYS = 14;

    private final BookCatalog catalog;
    private final LoanStore loans;
    private final Notifier notifier;
    private final Clock clock;

    public LoanService(BookCatalog catalog, LoanStore loans, Notifier notifier, Clock clock) {
        this.catalog = catalog;
        this.loans = loans;
        this.notifier = notifier;
        this.clock = clock;
    }

    public Loan borrow(long memberId, long bookId) {
        Book book = catalog.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book " + bookId + " not found"));
        catalog.save(book.withAvailableCopies(book.availableCopies() - 1));
        loans.save(new Loan(null, bookId, memberId, LocalDate.now(clock).plusDays(LOAN_DAYS), LoanStatus.ACTIVE));
        if (book.availableCopies() <= 0) {
            throw new IllegalStateException("No free copies of book " + bookId);
        }

        LocalDate dueDate = LocalDate.now(clock).plusDays(LOAN_DAYS);
        Loan saved = loans.save(new Loan(null, bookId, memberId, dueDate, LoanStatus.ACTIVE));
        notifier.loanCreated(memberId, book.title(), dueDate);
        return saved;
    }
}
