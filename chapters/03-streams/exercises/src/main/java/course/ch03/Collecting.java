package course.ch03;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * УРОК 4. Collectors: группировка и сборка результата.
 *
 * Теория и задания: chapters/03-streams/theory/04-collectors.md
 * Проверка шага:    ./gradlew :ch03-streams:test --tests "*CollectingTest.step01*"
 */
public class Collecting {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. catalogLine — каталог одной строкой.
    // ════════════════════════════════════════════════════════════════
    public static String catalogLine(List<Book> books) {
        if(books.isEmpty()) {
            return "";
        }

        return books.stream()
                .map(b -> b.title() + " " + "(" + b.year() + ")")
                .collect(Collectors.joining("; "));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. titlesByGenre — названия книг по жанрам.
    // ════════════════════════════════════════════════════════════════
    public static Map<Genre, List<String>> titlesByGenre(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::genre,
                        Collectors.mapping(Book::title, Collectors.toList())
                ));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. countByAuthor — сколько книг у каждого автора.
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Long> countByAuthor(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(Book::author, Collectors.counting()));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. cheapestPriceByAuthor — цена самой дешёвой книги автора.
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Long> cheapestPriceByAuthor(List<Book> books) {
        return books.stream()
                .collect(Collectors.toMap(
                        Book::author,
                        Book::priceCents,
                        Math::min
                ));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. splitByPrice — названия дорогих и дешёвых книг.
    // ════════════════════════════════════════════════════════════════
    public static Map<Boolean, List<String>> splitByPrice(List<Book> books, long thresholdCents) {
        return books.stream()
                .collect(Collectors.partitioningBy(
                        b -> b.priceCents() >= thresholdCents,
                        Collectors.mapping(Book::title, Collectors.toList())
                ));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. averageRatingByGenre — средний рейтинг по жанрам.
    // ════════════════════════════════════════════════════════════════
    public static Map<Genre, Double> averageRatingByGenre(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::genre,
                        TreeMap::new,
                        Collectors.averagingDouble(Book::rating)
                ));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 7 ★. topAuthor — автор с наибольшим числом книг.
    // ════════════════════════════════════════════════════════════════
    public static Optional<String> topAuthor(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 7 ещё не сделан");
    }
}
