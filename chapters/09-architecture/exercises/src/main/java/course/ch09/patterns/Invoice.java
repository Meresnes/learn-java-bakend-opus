package course.ch09.patterns;

import java.util.ArrayList;
import java.util.List;

/**
 * УРОК 3, ШАГ 3. Неизменяемый счёт, который собирается строителем.
 *
 * Теория и задания: chapters/09-architecture/theory/03-patterns.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*PatternsTest.step03*"
 *
 * Поля и конструктор счёта готовы. Тебе нужно написать методы счёта и строителя.
 */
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

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. subtotalCents — сумма без скидки.
    // ════════════════════════════════════════════════════════════════
    public long subtotalCents() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. totalCents — сумма к оплате со скидкой.
    // ════════════════════════════════════════════════════════════════
    public long totalCents() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    public static final class Builder {

        private String customer;
        private final List<InvoiceLine> lines = new ArrayList<>();
        private DiscountStrategy discount;

        private Builder() {
        }

        // ════════════════════════════════════════════════════════════════
        // ШАГ 3. Методы строителя.
        // ════════════════════════════════════════════════════════════════
        public Builder customer(String customer) {
            // твой код здесь ↓
            throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
        }

        public Builder line(String title, long priceCents, int quantity) {
            // твой код здесь ↓
            throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
        }

        public Builder discount(DiscountStrategy discount) {
            // твой код здесь ↓
            throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
        }

        public Invoice build() {
            // твой код здесь ↓
            throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
        }
    }
}
