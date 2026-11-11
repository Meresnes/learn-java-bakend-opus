package course.ch03;

import java.util.Comparator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.Optional;
import java.util.stream.IntStream;

/** ЭТАЛОН к уроку 3. */
public class StreamMath {

    // ШАГ 1
    public static long totalPrice(List<Book> books) {
        return books.stream()
                .mapToLong(Book::priceCents)
                .sum();
    }

    // ШАГ 2
    public static double averageRating(List<Book> books) {
        return books.stream()
                .mapToDouble(Book::rating)
                .average()
                .orElse(0.0);
    }

    // ШАГ 3
    public static Optional<Book> mostExpensive(List<Book> books) {
        return books.stream()
                .max(Comparator.comparingLong(Book::priceCents));
    }

    // ШАГ 4
    public static List<Integer> squaresUpTo(int n) {
        return IntStream.rangeClosed(1, n)
                .map(i -> i * i)
                .boxed()
                .toList();
    }

    // ШАГ 5
    public static Optional<String> longestTitle(List<Book> books) {
        return books.stream()
                .map(Book::title)
                .reduce((longest, title) -> title.length() > longest.length() ? title : longest);
    }

    // ШАГ 6
    public static PriceStats priceStats(List<Book> books) {
        if (books.isEmpty()) {
            return new PriceStats(0, 0, 0.0);
        }
        LongSummaryStatistics stats = books.stream()
                .mapToLong(Book::priceCents)
                .summaryStatistics();
        return new PriceStats(stats.getMin(), stats.getMax(), stats.getAverage());
    }
}
