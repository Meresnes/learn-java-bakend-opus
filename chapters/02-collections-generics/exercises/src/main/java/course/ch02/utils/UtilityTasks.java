package course.ch02.utils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Урок 5. Утилиты JDK: Objects, Arrays, Collections, String.
 */
public class UtilityTasks {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. requireNonBlank — проверка обязательного строкового параметра.
    // ════════════════════════════════════════════════════════════════
    public static String requireNonBlank(String value, String name) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. chunk — разбить список на пачки.
    // ════════════════════════════════════════════════════════════════
    public static <T> List<List<T>> chunk(List<T> list, int size) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. withExtra — ИСПРАВЬ БАГ: метод падает с UnsupportedOperationException.
    // ════════════════════════════════════════════════════════════════
    public static List<String> withExtra(String[] items, String extra) {
        List<String> list = Arrays.asList(items);
        list.add(extra);
        return list;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. sortedCopy — отсортированная копия массива.
    // ════════════════════════════════════════════════════════════════
    public static int[] sortedCopy(int[] numbers) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. mostFrequent — самый частый элемент.
    // ════════════════════════════════════════════════════════════════
    public static Optional<String> mostFrequent(Collection<String> items) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. joinNonEmpty — склеить непустые строки через разделитель.
    // ════════════════════════════════════════════════════════════════
    public static String joinNonEmpty(List<String> parts, String separator) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
