package course.ch04;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Цена с валютой для XML-обмена.
 *
 * УРОК 4, ШАГ 3. Добавь аннотации Jackson, чтобы XML получился таким, как описано в уроке.
 * Поля, конструкторы и методы менять не нужно.
 */
public class Price {
    private String currency;
    private BigDecimal amount;

    public Price() {
    }

    public Price(String currency, BigDecimal amount) {
        this.currency = currency;
        this.amount = amount;
    }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Price other
                && Objects.equals(currency, other.currency)
                && Objects.equals(amount, other.amount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(currency, amount);
    }

    @Override
    public String toString() {
        return "Price{" + currency + ", " + amount + "}";
    }
}
