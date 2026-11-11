package course.ch03;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** ЭТАЛОН к уроку 2. */
public class StreamBasics {

    // ШАГ 1
    public static List<String> titles(List<Book> books) {
        return books.stream()
                .map(Book::title)
                .toList();
    }

    // ШАГ 2
    public static List<String> titlesCheaperThan(List<Book> books, long priceCents) {
        return books.stream()
                .filter(book -> book.priceCents() < priceCents)
                .map(Book::title)
                .sorted()
                .toList();
    }

    // ШАГ 3
    public static List<Book> topRated(List<Book> books, int n) {
        return books.stream()
                .sorted(Comparator.comparingDouble(Book::rating).reversed()
                        .thenComparing(Book::title))
                .limit(n)
                .toList();
    }

    // ШАГ 4
    public static List<String> allTags(List<Book> books) {
        return books.stream()
                .flatMap(book -> book.tags().stream())
                .distinct()
                .sorted()
                .toList();
    }

    // ШАГ 5
    public static boolean hasBookBy(List<Book> books, String author) {
        return books.stream()
                .anyMatch(book -> book.author().equalsIgnoreCase(author));
    }

    // ШАГ 5
    public static Optional<Book> firstOfGenre(List<Book> books, Genre genre) {
        return books.stream()
                .filter(book -> book.genre() == genre)
                .findFirst();
    }

    // ШАГ 6
    public static String genreSummary(List<Book> books, Genre genre) {
        // Стрим одноразовый: после count() его нельзя использовать снова.
        // Собираем результат один раз в список и работаем со списком.
        List<String> titles = books.stream()
                .filter(book -> book.genre() == genre)
                .map(Book::title)
                .toList();
        return titles.size() + " books: " + String.join(", ", titles);
    }
}
