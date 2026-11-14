package course.ch06.manual;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;
import course.ch06.domain.Notifier;

import java.util.NoSuchElementException;

/** ЭТАЛОН к уроку 1, шаг 1. */
public class BorrowService {

    private final BookRepository books;
    private final Notifier notifier;

    public BorrowService(BookRepository books, Notifier notifier) {
        this.books = books;
        this.notifier = notifier;
    }

    public void borrow(String isbn, String member) {
        Book book = books.findByIsbn(isbn)
                .orElseThrow(() -> new NoSuchElementException("Book not found: " + isbn));
        if (book.availableCopies() == 0) {
            throw new IllegalStateException("No free copies: " + book.title());
        }
        books.save(book.withAvailableCopies(book.availableCopies() - 1));
        notifier.send(member, "You borrowed " + book.title());
    }
}
