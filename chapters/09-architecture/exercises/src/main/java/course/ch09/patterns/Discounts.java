package course.ch09.patterns;

/**
 * УРОК 3, ШАГИ 1–2. Стратегии скидки и фабрика стратегий.
 *
 * Теория и задания: chapters/09-architecture/theory/03-patterns.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*PatternsTest.step01*"
 */
public final class Discounts {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. none — скидки нет.
    // ════════════════════════════════════════════════════════════════
    public static DiscountStrategy none() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. percent — скидка в процентах.
    // ════════════════════════════════════════════════════════════════
    public static DiscountStrategy percent(int percent) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. fixed — скидка фиксированной суммой.
    // ════════════════════════════════════════════════════════════════
    public static DiscountStrategy fixed(long amountCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. fromCode — стратегия по коду из запроса.
    // ════════════════════════════════════════════════════════════════
    public static DiscountStrategy fromCode(String code) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    private Discounts() {
    }
}
