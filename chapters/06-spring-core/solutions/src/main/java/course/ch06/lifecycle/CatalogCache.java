package course.ch06.lifecycle;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** ЭТАЛОН к уроку 4, шаг 3. Кэш каталога: загружается при старте, очищается при остановке. */
@Component
public class CatalogCache {

    private final BookRepository books;
    private final Map<String, Book> cache = new HashMap<>();
    private boolean closed;

    public CatalogCache(BookRepository books) {
        this.books = books;
    }

    @PostConstruct
    public void load() {
        books.findAll().forEach(book -> cache.put(book.isbn(), book));
    }

    @PreDestroy
    public void close() {
        cache.clear();
        closed = true;
    }

    public Optional<Book> get(String isbn) {
        return Optional.ofNullable(cache.get(isbn));
    }

    public int size() {
        return cache.size();
    }

    public boolean isClosed() {
        return closed;
    }
}
