package course.ch02.generics;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class GenericUtils {

    public static <T> T firstOrDefault(List<T> list, T defaultValue) {
        return list.isEmpty() ? defaultValue : list.get(0);
    }

    public static <T extends Comparable<T>> T max(Collection<T> items) {
        if (items.isEmpty()) {
            throw new NoSuchElementException("Collection is empty");
        }
        T best = null;
        for (T item : items) {
            if (best == null || item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    public static double sum(Collection<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) {
            total += n.doubleValue();
        }
        return total;
    }

    public static void fillWithRange(List<? super Integer> target, int from, int toExclusive) {
        for (int i = from; i < toExclusive; i++) {
            target.add(i);
        }
    }

    public static <K, V> Map<V, K> invert(Map<K, V> map) {
        Map<V, K> result = new HashMap<>();
        for (Map.Entry<K, V> e : map.entrySet()) {
            K previous = result.put(e.getValue(), e.getKey());
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate value: " + e.getValue());
            }
        }
        return result;
    }
}
