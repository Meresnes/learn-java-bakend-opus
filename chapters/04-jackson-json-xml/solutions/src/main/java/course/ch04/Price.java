package course.ch04;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Цена с валютой для XML-обмена.
 */
@JacksonXmlRootElement(localName = "price")
public class Price {

    @JacksonXmlProperty(isAttribute = true)
    private String currency;
    @JacksonXmlText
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
