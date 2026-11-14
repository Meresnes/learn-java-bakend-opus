package course.ch09.patterns;

/** ЭТАЛОН к уроку 3, шаги 1–2. Реализации стратегии скидки и фабрика. */
public final class Discounts {

    // ШАГ 1
    public static DiscountStrategy none() {
        return price -> price;
    }

    public static DiscountStrategy percent(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percent must be 0..100: " + percent);
        }
        return price -> price * (100 - percent) / 100;
    }

    public static DiscountStrategy fixed(long amountCents) {
        if (amountCents < 0) {
            throw new IllegalArgumentException("Amount must be >= 0: " + amountCents);
        }
        return price -> Math.max(0, price - amountCents);
    }

    // ШАГ 2
    public static DiscountStrategy fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Discount code is required");
        }
        String normalized = code.strip().toUpperCase();
        try {
            if (normalized.equals("NONE")) {
                return none();
            }
            if (normalized.startsWith("PERCENT:")) {
                return percent(Integer.parseInt(normalized.substring("PERCENT:".length())));
            }
            if (normalized.startsWith("FIXED:")) {
                return fixed(Long.parseLong(normalized.substring("FIXED:".length())));
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid discount code: " + code, e);
        }
        throw new IllegalArgumentException("Unknown discount code: " + code);
    }

    private Discounts() {
    }
}
