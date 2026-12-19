package course.ch03;

import java.util.Comparator;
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
        return books.stream()
                .map(Book::title)
                .filter(b -> !b.isBlank())
                .toList();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. titlesCheaperThan — названия книг дешевле заданной цены.
    // ════════════════════════════════════════════════════════════════
    public static List<String> titlesCheaperThan(List<Book> books, long priceCents) {
        return books.stream()
                .filter(b -> b.priceCents() < priceCents)
                .map(Book::title)
                .sorted()
                .toList();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. topRated — n книг с лучшим рейтингом.
    // ════════════════════════════════════════════════════════════════
    public static List<Book> topRated(List<Book> books, int n) {
        if (books.size() <= n) {
            return books;
        }

        return books.stream()
                .sorted(Comparator.comparingDouble(Book::rating).reversed()
                        .thenComparing(Book::title))
                .limit(n)
                .toList();

    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. allTags — все теги каталога без повторов.
    // ════════════════════════════════════════════════════════════════
    public static List<String> allTags(List<Book> books) {
        return books.stream()
                .flatMap(b -> b.tags().stream())
                .distinct()
                .sorted()
                .toList();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. hasBookBy — есть ли в каталоге книги автора.
    // ════════════════════════════════════════════════════════════════
    public static boolean hasBookBy(List<Book> books, String author) {
        return books.stream().anyMatch(b -> b.author().equalsIgnoreCase(author));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. firstOfGenre — первая книга жанра.
    // ════════════════════════════════════════════════════════════════
    public static Optional<Book> firstOfGenre(List<Book> books, Genre genre) {
        return books.stream()
                .filter(b -> b.genre().equals(genre))
                .findFirst();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. genreSummary — ИСПРАВЬ БАГ: метод падает с IllegalStateException.
    // ════════════════════════════════════════════════════════════════
    public static String genreSummary(List<Book> books, Genre genre) {
        List<Book> filteredSelected = books.stream().filter(book -> book.genre() == genre).toList();

        long count = filteredSelected.size();

        List<String> titles = filteredSelected.stream().map(Book::title).toList();

        return count + " books: " + String.join(", ", titles);
    }
}
