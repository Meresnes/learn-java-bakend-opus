package course.ch06.spring;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;
import course.ch06.domain.Notifier;

import java.util.NoSuchElementException;

/**
 * Выдача книги. Логика та же, что в уроке 1.
 *
 * УРОК 2, ШАГ 2. Сделай класс бином. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/02-spring-container.md
 */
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
