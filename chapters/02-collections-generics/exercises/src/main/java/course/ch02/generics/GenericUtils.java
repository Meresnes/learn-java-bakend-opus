package course.ch02.generics;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Урок 1. Обобщённые методы, ограничения и wildcards.
 * Сигнатуры уже написаны: научись их читать и реализуй тела.
 */
public class GenericUtils {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. firstOrDefault — первый элемент или значение по умолчанию.
    // ════════════════════════════════════════════════════════════════
    public static <T> T firstOrDefault(List<T> list, T defaultValue) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. max — наибольший элемент коллекции.
    // ════════════════════════════════════════════════════════════════
    public static <T extends Comparable<T>> T max(Collection<T> items) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. sum — сумма любых чисел.
    // ════════════════════════════════════════════════════════════════
    public static double sum(Collection<? extends Number> numbers) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. fillWithRange — добавить в список числа диапазона.
    // ════════════════════════════════════════════════════════════════
    public static void fillWithRange(List<? super Integer> target, int from, int toExclusive) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. invert — поменять местами ключи и значения словаря.
    // ════════════════════════════════════════════════════════════════
    public static <K, V> Map<V, K> invert(Map<K, V> map) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
