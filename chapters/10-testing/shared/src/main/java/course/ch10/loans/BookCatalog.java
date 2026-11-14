package course.ch10.loans;

import java.util.Optional;

/** Готовый код урока 2. Хранилище книг. Реализации в этом уроке нет: в тестах его заменяет мок. */
public interface BookCatalog {

    Optional<Book> findById(long id);

    void save(Book book);
}
