package course.ch03;

import java.util.List;
import java.util.Optional;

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
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. averageRating — средний рейтинг книг.
    // ════════════════════════════════════════════════════════════════
    public static double averageRating(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. mostExpensive — самая дорогая книга.
    // ════════════════════════════════════════════════════════════════
    public static Optional<Book> mostExpensive(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. squaresUpTo — квадраты чисел от 1 до n.
    // ════════════════════════════════════════════════════════════════
    public static List<Integer> squaresUpTo(int n) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. longestTitle — самое длинное название.
    // ════════════════════════════════════════════════════════════════
    public static Optional<String> longestTitle(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. priceStats — минимальная, максимальная и средняя цена.
    // ════════════════════════════════════════════════════════════════
    public static PriceStats priceStats(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
