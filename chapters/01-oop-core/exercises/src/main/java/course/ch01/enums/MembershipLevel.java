package course.ch01.enums;

/**
 * Урок 4. Уровень членства: enum с полями и методами.
 */
public enum MembershipLevel {
    BASIC(3, 0),
    STUDENT(5, 50),
    PREMIUM(10, 20);

    private final int maxBooks;
    private final int discountPercent;

    MembershipLevel(int maxBooks, int discountPercent) {
        this.maxBooks = maxBooks;
        this.discountPercent = discountPercent;
    }

    public int maxBooks() {
        return maxBooks;
    }

    public int discountPercent() {
        return discountPercent;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. applyDiscount — цена со скидкой уровня.
    // ════════════════════════════════════════════════════════════════
    public long applyDiscount(long priceCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. fromCode — уровень членства по строковому коду из запроса.
    // ════════════════════════════════════════════════════════════════
    public static MembershipLevel fromCode(String code) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }
}
