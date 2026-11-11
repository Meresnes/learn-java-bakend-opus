package course.ch02.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;

public class UtilityTasks {

    public static String requireNonBlank(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.strip();
    }

    public static <T> List<List<T>> chunk(List<T> list, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("size must be > 0");
        }
        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            result.add(List.copyOf(list.subList(i, Math.min(i + size, list.size()))));
        }
        return result;
    }

    public static List<String> withExtra(String[] items, String extra) {
        // Arrays.asList — фиксированный размер. Копируем в настоящий ArrayList.
        List<String> list = new ArrayList<>(Arrays.asList(items));
        list.add(extra);
        return list;
    }

    public static int[] sortedCopy(int[] numbers) {
        int[] copy = Arrays.copyOf(numbers, numbers.length);
        Arrays.sort(copy);
        return copy;
    }

    public static Optional<String> mostFrequent(Collection<String> items) {
        String best = null;
        int bestCount = 0;
        for (String candidate : new TreeSet<>(items)) {          // уникальные, по алфавиту
            int count = Collections.frequency(items, candidate);
            if (count > bestCount) {                              // строго больше → при равенстве остаётся меньший
                best = candidate;
                bestCount = count;
            }
        }
        return Optional.ofNullable(best);
    }

    public static String joinNonEmpty(List<String> parts, String separator) {
        List<String> filtered = new ArrayList<>();
        for (String p : parts) {
            if (p != null && !p.isEmpty()) {
                filtered.add(p);
            }
        }
        return String.join(separator, filtered);
    }
}
