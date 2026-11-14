package course.ch08.library;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * УРОК 2 и УРОК 3, ШАГ 4. Репозиторий книг.
 *
 * Теория и задания: chapters/08-spring-data-jpa/theory/02-relations-queries.md
 * Проверка шага:    ./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest.step02*"
 *
 * Методы ниже — временные заглушки (default-методы с телом). В своём шаге каждую заглушку
 * нужно заменить настоящим методом репозитория, без тела. Имена методов и их параметры не меняй:
 * их вызывают тесты.
 */
public interface BookRepository {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. Книги жанра, по названию.
    // ════════════════════════════════════════════════════════════════
    default List<Book> findByGenreOrderByTitle(Genre genre) {
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. Книги автора с точно таким именем, по названию.
    // ════════════════════════════════════════════════════════════════
    default List<Book> findByAuthorNameOrderByTitle(String authorName) {
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. Книги дешевле указанной цены: от дешёвых к дорогим, при равной цене по названию.
    // ════════════════════════════════════════════════════════════════
    default List<Book> findByPriceCentsLessThanOrderByPriceCentsAscTitleAsc(long maxPriceCents) {
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Книги авторов из указанной страны, по названию (запрос JPQL).
    // ════════════════════════════════════════════════════════════════
    default List<Book> booksOfCountry(String country) {
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Сводка по жанрам (запрос JPQL).
    // ════════════════════════════════════════════════════════════════
    default List<GenreStats> genreStats() {
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. Книги жанра постранично.
    // ════════════════════════════════════════════════════════════════
    default Page<Book> findByGenre(Genre genre, Pageable pageable) {
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // УРОК 3, ШАГ 4. Все книги вместе с авторами одним запросом, по названию.
    // ════════════════════════════════════════════════════════════════
    default List<Book> findAllWithAuthor() {
        throw new UnsupportedOperationException("Урок 3, ШАГ 4 ещё не сделан");
    }
}
