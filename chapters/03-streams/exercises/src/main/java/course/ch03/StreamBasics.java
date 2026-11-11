package course.ch03;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * УРОК 2. Основы Stream API.
 *
 * Теория и задания: chapters/03-streams/theory/02-stream-basics.md
 * Проверка шага:    ./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step01*"
 */
public class StreamBasics {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. titles — названия всех книг.
    // ════════════════════════════════════════════════════════════════
    public static List<String> titles(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. titlesCheaperThan — названия книг дешевле заданной цены.
    // ════════════════════════════════════════════════════════════════
    public static List<String> titlesCheaperThan(List<Book> books, long priceCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. topRated — n книг с лучшим рейтингом.
    // ════════════════════════════════════════════════════════════════
    public static List<Book> topRated(List<Book> books, int n) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. allTags — все теги каталога без повторов.
    // ════════════════════════════════════════════════════════════════
    public static List<String> allTags(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. hasBookBy — есть ли в каталоге книги автора.
    // ════════════════════════════════════════════════════════════════
    public static boolean hasBookBy(List<Book> books, String author) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. firstOfGenre — первая книга жанра.
    // ════════════════════════════════════════════════════════════════
    public static Optional<Book> firstOfGenre(List<Book> books, Genre genre) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. genreSummary — ИСПРАВЬ БАГ: метод падает с IllegalStateException.
    // ════════════════════════════════════════════════════════════════
    public static String genreSummary(List<Book> books, Genre genre) {
        Stream<Book> selected = books.stream().filter(book -> book.genre() == genre);
        long count = selected.count();
        List<String> titles = selected.map(Book::title).toList();
        return count + " books: " + String.join(", ", titles);
    }
}
