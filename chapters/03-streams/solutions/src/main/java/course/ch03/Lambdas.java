package course.ch03;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** ЭТАЛОН к уроку 1. Твоё решение может отличаться: главное, что тесты проходят. */
public class Lambdas {

    // ШАГ 1
    public static Predicate<String> longerThan(int n) {
        return s -> s.length() > n;
    }

    // ШАГ 2
    public static Function<String, String> normalizer() {
        Function<String, String> strip = String::strip;
        return strip.andThen(String::toLowerCase);
        // то же одной лямбдой: return s -> s.strip().toLowerCase();
    }

    // ШАГ 3
    public static <T> List<T> filter(List<T> items, Predicate<T> condition) {
        List<T> result = new ArrayList<>();
        for (T item : items) {
            if (condition.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    // ШАГ 4
    public static <T, R> List<R> mapAll(List<T> items, Function<T, R> mapper) {
        List<R> result = new ArrayList<>();
        for (T item : items) {
            result.add(mapper.apply(item));
        }
        return result;
    }

    // ШАГ 5
    public static Supplier<Integer> counter() {
        // Локальную переменную int менять из лямбды нельзя, поэтому счётчик живёт в объекте.
        AtomicInteger current = new AtomicInteger();
        return current::incrementAndGet;
    }

    // ШАГ 6
    public static <T> Predicate<T> allOf(List<Predicate<T>> conditions) {
        Predicate<T> result = item -> true;
        for (Predicate<T> condition : conditions) {
            result = result.and(condition);
        }
        return result;
    }
}
