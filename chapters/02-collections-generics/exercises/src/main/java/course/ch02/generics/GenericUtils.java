package course.ch02.generics;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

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
        return list.isEmpty() ? defaultValue : list.get(0) ;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. max — наибольший элемент коллекции.
    // ════════════════════════════════════════════════════════════════
    public static <T extends Comparable<T>> T max(Collection<T> items) {
        if (items.isEmpty()) {
            throw new NoSuchElementException("Collection is empty");
        }

        T res = null;

        for (T i : items) {
            if (res == null || (i.compareTo(res) > 0)) {
                res = i;
            }
        }

        return res;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. sum — сумма любых чисел.
    // ════════════════════════════════════════════════════════════════
    public static double sum(Collection<? extends Number> numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("e");
        }

        Number res = 0;

        for (Number i : numbers) {
            res = res.doubleValue() + i.doubleValue();
        }

        return res.doubleValue();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. fillWithRange — добавить в список числа диапазона.
    // ════════════════════════════════════════════════════════════════
    public static void fillWithRange(List<? super Integer> target, int from, int toExclusive) {
        if (target == null) {
            throw new IllegalArgumentException("e");
        }

//        target.a
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. invert — поменять местами ключи и значения словаря.
    // ════════════════════════════════════════════════════════════════
    public static <K, V> Map<V, K> invert(Map<K, V> map) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
