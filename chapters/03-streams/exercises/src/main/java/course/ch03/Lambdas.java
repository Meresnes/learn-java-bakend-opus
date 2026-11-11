package course.ch03;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * УРОК 1. Лямбды и функциональные интерфейсы.
 *
 * Теория и задания: chapters/03-streams/theory/01-lambdas.md
 * Проверка шага:    ./gradlew :ch03-streams:test --tests "*LambdasTest.step01*"
 */
public class Lambdas {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. longerThan — условие «строка длиннее n символов».
    // ════════════════════════════════════════════════════════════════
    public static Predicate<String> longerThan(int n) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. normalizer — функция, приводящая строку к единому виду.
    // ════════════════════════════════════════════════════════════════
    public static Function<String, String> normalizer() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. filter — оставить элементы, подходящие под условие.
    // ════════════════════════════════════════════════════════════════
    public static <T> List<T> filter(List<T> items, Predicate<T> condition) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. mapAll — преобразовать каждый элемент списка.
    // ════════════════════════════════════════════════════════════════
    public static <T, R> List<R> mapAll(List<T> items, Function<T, R> mapper) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. counter — поставщик номеров: 1, 2, 3...
    // ════════════════════════════════════════════════════════════════
    public static Supplier<Integer> counter() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. allOf — одно условие из нескольких («все сразу»).
    // ════════════════════════════════════════════════════════════════
    public static <T> Predicate<T> allOf(List<Predicate<T>> conditions) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
