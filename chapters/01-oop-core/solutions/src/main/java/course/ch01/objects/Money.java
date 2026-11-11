package course.ch01.objects;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(long cents, String currency) {

    public Money {
        Objects.requireNonNull(currency, "currency");
        currency = currency.toUpperCase();
        if (currency.length() != 3) {
            throw new IllegalArgumentException("Currency must be a 3-letter code: " + currency);
        }
    }

    public static Money rub(long cents) {
        return new Money(cents, "RUB");
    }

    public Money plus(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + currency + " vs " + other.currency);
        }
        return new Money(cents + other.cents, currency);
    }

    public Money times(int quantity) {
        return new Money(cents * quantity, currency);
    }

    @Override
    public String toString() {
        return BigDecimal.valueOf(cents, 2).toPlainString() + " " + currency;
    }
}
