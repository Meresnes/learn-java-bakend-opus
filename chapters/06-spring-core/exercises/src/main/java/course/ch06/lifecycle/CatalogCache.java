package course.ch06.lifecycle;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Кэш каталога в памяти: чтобы не обращаться к хранилищу за каждой книгой.
 *
 * УРОК 4, ШАГ 3. Теория и задания: chapters/06-spring-core/theory/04-profiles-lifecycle.md
 * Проверка шага: ./gradlew :ch06-spring-core:test --tests "*ProfilesLifecycleTest.step03*"
 */
@Component
public class CatalogCache {

    private final BookRepository books;
    private final Map<String, Book> cache = new HashMap<>();
    private boolean closed;

    public CatalogCache(BookRepository books) {
        this.books = books;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. load — заполнить кэш, когда бин создан.
    // ════════════════════════════════════════════════════════════════
    public void load() {
        // твой код здесь ↓
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. close — очистить кэш, когда контейнер закрывается.
    // ════════════════════════════════════════════════════════════════
    public void close() {
        // твой код здесь ↓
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
