package course.ch10.web;

import java.util.Optional;

/**
 * Готовый код урока 3. Сервис книг, которым пользуется контроллер.
 * В тестах контроллера его заменяет мок; настоящая реализация — {@link InMemoryBookService}.
 */
public interface BookService {

    Optional<BookDto> find(long id);

    BookDto create(CreateBookRequest request);
}
