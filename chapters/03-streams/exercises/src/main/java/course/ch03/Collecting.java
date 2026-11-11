package course.ch03;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. titlesByGenre — названия книг по жанрам.
    // ════════════════════════════════════════════════════════════════
    public static Map<Genre, List<String>> titlesByGenre(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. countByAuthor — сколько книг у каждого автора.
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Long> countByAuthor(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. cheapestPriceByAuthor — цена самой дешёвой книги автора.
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Long> cheapestPriceByAuthor(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. splitByPrice — названия дорогих и дешёвых книг.
    // ════════════════════════════════════════════════════════════════
    public static Map<Boolean, List<String>> splitByPrice(List<Book> books, long thresholdCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. averageRatingByGenre — средний рейтинг по жанрам.
    // ════════════════════════════════════════════════════════════════
    public static Map<Genre, Double> averageRatingByGenre(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 7 ★. topAuthor — автор с наибольшим числом книг.
    // ════════════════════════════════════════════════════════════════
    public static Optional<String> topAuthor(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 7 ещё не сделан");
    }
}
