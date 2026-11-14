package course.ch06.domain;

import java.util.List;
import java.util.Optional;

/** Готовый код. Хранилище книг. Как именно хранятся книги, интерфейс не говорит. */
public interface BookRepository {

    Optional<Book> findByIsbn(String isbn);

    /** Все книги в порядке добавления. */
    List<Book> findAll();

    /** Добавляет книгу или заменяет книгу с тем же ISBN. */
    void save(Book book);
}
