package course.ch08.library;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** ЭТАЛОН к уроку 3, шаги 2–4. */
@Service
public class LibraryService {

    private final BookRepository books;

    public LibraryService(BookRepository books) {
        this.books = books;
    }

    // ШАГ 2
    @Transactional
    public void borrow(long bookId) {
        Book book = find(bookId);
        if (book.getCopies() == 0) {
            throw new IllegalStateException("No free copies: " + book.getTitle());
        }
        book.setCopies(book.getCopies() - 1);
        // save() не нужен: объект управляется Hibernate, изменения запишутся при завершении транзакции
    }

    // ШАГ 3
    @Transactional
    public void restock(List<Long> bookIds, int amount) {
        for (long id : bookIds) {
            Book book = find(id);
            book.setCopies(book.getCopies() + amount);
        }
    }

    // ШАГ 4
    @Transactional(readOnly = true)
    public List<String> catalog() {
        return books.findAllWithAuthor().stream()
                .map(book -> book.getTitle() + " — " + book.getAuthor().getName())
                .toList();
    }

    private Book find(long id) {
        return books.findById(id).orElseThrow(() -> new NoSuchElementException("Book not found: " + id));
    }
}
