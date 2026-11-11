package course.ch01.enums;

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

    public long applyDiscount(long priceCents) {
        return priceCents * (100 - discountPercent) / 100;
    }

    public static MembershipLevel fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Unknown membership level: null");
        }
        try {
            return valueOf(code.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown membership level: " + code.strip(), e);
        }
    }
}
