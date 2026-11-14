package project02;

import java.util.List;
import java.util.Optional;

/** Готовый код. Операции с таблицей books. Ошибки базы — {@link DataAccessException}. */
public interface BookDao {

    /** Книга по ISBN (бизнес-ключу). */
    Optional<Book> findByIsbn(String isbn);

    /** Все книги, отсортированные по названию. */
    List<Book> findAll();

    /** Книги издательства, отсортированные по названию. */
    List<Book> findByPublisher(long publisherId);

    /** Сохраняет новую книгу и возвращает её с идентификатором из базы. */
    Book save(Book book);

    /** Обновляет все поля книги с таким id, кроме самого id. false — такой нет. */
    boolean update(Book book);

    /** Удаляет книгу по ISBN. false — такой нет. */
    boolean deleteByIsbn(String isbn);
}
