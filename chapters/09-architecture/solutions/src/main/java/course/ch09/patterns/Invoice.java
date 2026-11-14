package course.ch09.patterns;

import java.util.ArrayList;
import java.util.List;

/** ЭТАЛОН к уроку 3, шаг 3. Неизменяемый счёт со строителем. */
public final class Invoice {

    private final String customer;
    private final List<InvoiceLine> lines;
    private final DiscountStrategy discount;

    private Invoice(Builder builder) {
        this.customer = builder.customer;
        this.lines = List.copyOf(builder.lines);
        this.discount = builder.discount;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String customer() { return customer; }
    public List<InvoiceLine> lines() { return lines; }

    public long subtotalCents() {
        return lines.stream().mapToLong(InvoiceLine::amountCents).sum();
    }

    public long totalCents() {
        return discount.apply(subtotalCents());
    }

    public static final class Builder {

        private String customer;
        private final List<InvoiceLine> lines = new ArrayList<>();
        private DiscountStrategy discount = Discounts.none();

        private Builder() {
        }

        public Builder customer(String customer) {
            this.customer = customer;
            return this;
        }

        public Builder line(String title, long priceCents, int quantity) {
            lines.add(new InvoiceLine(title, priceCents, quantity));
            return this;
        }

        public Builder discount(DiscountStrategy discount) {
            this.discount = discount;
            return this;
        }

        public Invoice build() {
            if (customer == null || customer.isBlank()) {
                throw new IllegalStateException("Customer is required");
            }
            if (lines.isEmpty()) {
                throw new IllegalStateException("Invoice must have at least one line");
            }
            return new Invoice(this);
        }
    }
}
