package course.ch10.web;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Готовый код урока 3. Простая реализация сервиса в памяти — для запуска приложения. */
@Service
public class InMemoryBookService implements BookService {

    private final Map<Long, BookDto> books = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public Optional<BookDto> find(long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public BookDto create(CreateBookRequest request) {
        BookDto book = new BookDto(ids.incrementAndGet(), request.title(), request.author());
        books.put(book.id(), book);
        return book;
    }
}
