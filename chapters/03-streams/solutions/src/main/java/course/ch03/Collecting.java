package course.ch03;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** ЭТАЛОН к уроку 4. */
public class Collecting {

    // ШАГ 1
    public static String catalogLine(List<Book> books) {
        return books.stream()
                .map(book -> book.title() + " (" + book.year() + ")")
                .collect(Collectors.joining("; "));
    }

    // ШАГ 2
    public static Map<Genre, List<String>> titlesByGenre(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::genre,
                        Collectors.mapping(Book::title, Collectors.toList())));
    }

    // ШАГ 3
    public static Map<String, Long> countByAuthor(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(Book::author, Collectors.counting()));
    }

    // ШАГ 4
    public static Map<String, Long> cheapestPriceByAuthor(List<Book> books) {
        return books.stream()
                .collect(Collectors.toMap(
                        Book::author,
                        Book::priceCents,
                        Math::min));          // что делать, если автор уже есть в словаре
    }

    // ШАГ 5
    public static Map<Boolean, List<String>> splitByPrice(List<Book> books, long thresholdCents) {
        return books.stream()
                .collect(Collectors.partitioningBy(
                        book -> book.priceCents() >= thresholdCents,
                        Collectors.mapping(Book::title, Collectors.toList())));
    }

    // ШАГ 6
    public static Map<Genre, Double> averageRatingByGenre(List<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::genre,
                        TreeMap::new,                               // какой словарь создать
                        Collectors.averagingDouble(Book::rating)));
    }

    // ШАГ 7
    public static Optional<String> topAuthor(List<Book> books) {
        return countByAuthor(books).entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
