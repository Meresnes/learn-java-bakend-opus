package course.ch03;

import java.util.*;
import java.util.stream.IntStream;

/**
 * УРОК 3. Итоговые значения: суммы, средние, максимумы.
 *
 * Теория и задания: chapters/03-streams/theory/03-reduction.md
 * Проверка шага:    ./gradlew :ch03-streams:test --tests "*StreamMathTest.step01*"
 */
public class StreamMath {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. totalPrice — суммарная стоимость книг.
    // ════════════════════════════════════════════════════════════════
    public static long totalPrice(List<Book> books) {
        return books.stream()
                .mapToLong(Book::priceCents)
                .sum();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. averageRating — средний рейтинг книг.
    // ════════════════════════════════════════════════════════════════
    public static double averageRating(List<Book> books) {
        return books.stream()
                .mapToDouble(Book::rating)
                .average()
                .orElse(0.0);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. mostExpensive — самая дорогая книга.
    // ════════════════════════════════════════════════════════════════
    public static Optional<Book> mostExpensive(List<Book> books) {
        return books.stream()
                .max(Comparator.comparingDouble(Book::priceCents));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. squaresUpTo — квадраты чисел от 1 до n.
    // ════════════════════════════════════════════════════════════════
    public static List<Integer> squaresUpTo(int n) {
        return IntStream.rangeClosed(1, n)
                .map(c -> c*c)
                .boxed()
                .toList();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. longestTitle — самое длинное название.
    // ════════════════════════════════════════════════════════════════
    public static Optional<String> longestTitle(List<Book> books) {
        return books.stream().map(Book::title)
                .reduce((acc, n) -> acc.length() < n.length() ? n : acc);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. priceStats — минимальная, максимальная и средняя цена.
    // ════════════════════════════════════════════════════════════════
    public static PriceStats priceStats(List<Book> books) {
        if (books.isEmpty()) {
            return new PriceStats(0, 0, 0.0);
        }

        LongSummaryStatistics stat = books.stream()
                .mapToLong(Book::priceCents)
                .summaryStatistics();

        return new PriceStats(stat.getMin(), stat.getMax(), stat.getAverage());
    }
}
