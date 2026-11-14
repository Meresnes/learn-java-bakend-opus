package course.ch07.books;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Готовый код. Каталог книг в памяти — заменитель базы данных до главы 08.
 * Бин-одиночка: им пользуются все запросы сразу, поэтому коллекции потокобезопасные.
 */
@Service
public class BookStore {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public BookStore() {
        reset();
    }

    /** Возвращает каталог в исходное состояние. Нужен тестам. */
    public synchronized void reset() {
        books.clear();
        sequence.set(0);
        create(new BookRequest("9780132350884", "Clean Code", "Robert Martin", 2008, 3500));
        create(new BookRequest("9780134685991", "Effective Java", "Joshua Bloch", 2018, 4200));
        create(new BookRequest("9780441013593", "Dune", "Frank Herbert", 1965, 1500));
        create(new BookRequest("9780134494166", "Clean Architecture", "Robert Martin", 2017, 3900));
    }

    /** Все книги по возрастанию id. */
    public List<Book> findAll() {
        List<Book> result = new ArrayList<>(books.values());
        result.sort((a, b) -> Long.compare(a.id(), b.id()));
        return result;
    }

    /** Книги, в имени автора которых есть указанный текст (без учёта регистра), по возрастанию id. */
    public List<Book> findByAuthor(String authorPart) {
        String needle = authorPart.toLowerCase();
        return findAll().stream()
                .filter(book -> book.author().toLowerCase().contains(needle))
                .toList();
    }

    public Optional<Book> findById(long id) {
        return Optional.ofNullable(books.get(id));
    }

    /** Добавляет книгу и возвращает её с выданным id. */
    public Book create(BookRequest request) {
        long id = sequence.incrementAndGet();
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year(), request.priceCents());
        books.put(id, book);
        return book;
    }

    /** Заменяет данные книги. Пустой результат — книги с таким id нет. */
    public Optional<Book> update(long id, BookRequest request) {
        if (!books.containsKey(id)) {
            return Optional.empty();
        }
        Book book = new Book(id, request.isbn(), request.title(), request.author(), request.year(), request.priceCents());
        books.put(id, book);
        return Optional.of(book);
    }

    /** Удаляет книгу. false — книги с таким id нет. */
    public boolean delete(long id) {
        return books.remove(id) != null;
    }
}
