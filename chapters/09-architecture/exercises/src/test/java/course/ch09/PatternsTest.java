package course.ch09;

import course.ch09.patterns.CsvInvoiceExporter;
import course.ch09.patterns.DiscountStrategy;
import course.ch09.patterns.Discounts;
import course.ch09.patterns.Invoice;
import course.ch09.patterns.LegacyPaymentAdapter;
import course.ch09.patterns.LegacyPaymentGateway;
import course.ch09.patterns.MarkdownInvoiceExporter;
import course.ch09.patterns.PaymentProcessor;
import course.ch09.patterns.PaymentResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/** Проверки урока 3. Этот файл менять не нужно. */
@DisplayName("Урок 3")
class PatternsTest {

    @Test
    @DisplayName("Шаг 1 · стратегии скидки")
    void step01_strategies() {
        assertThat(Discounts.none().apply(1000)).isEqualTo(1000);
        assertThat(Discounts.percent(20).apply(1000)).isEqualTo(800);
        assertThat(Discounts.percent(10).apply(999)).as("округление вниз").isEqualTo(899);
        assertThat(Discounts.percent(100).apply(1000)).isZero();
        assertThat(Discounts.fixed(300).apply(1000)).isEqualTo(700);
        assertThat(Discounts.fixed(3000).apply(1000)).as("цена не уходит в минус").isZero();
        assertThatThrownBy(() -> Discounts.percent(101)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Discounts.percent(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Discounts.fixed(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 2 · фабрика: стратегия по коду")
    void step02_factory() {
        assertThat(Discounts.fromCode("NONE").apply(1000)).isEqualTo(1000);
        assertThat(Discounts.fromCode("PERCENT:15").apply(1000)).isEqualTo(850);
        assertThat(Discounts.fromCode(" percent:50 ").apply(1000)).as("регистр и пробелы не важны").isEqualTo(500);
        assertThat(Discounts.fromCode("FIXED:250").apply(1000)).isEqualTo(750);
        assertThatThrownBy(() -> Discounts.fromCode("GIFT")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Discounts.fromCode("PERCENT:many")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Discounts.fromCode("PERCENT:150")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Discounts.fromCode(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 3 · строитель счёта")
    void step03_builder() {
        DiscountStrategy tenPercentOff = price -> price * 90 / 100;   // своя стратегия, без Discounts
        Invoice invoice = Invoice.builder()
                .customer("Ann")
                .line("Dune", 1500, 2)
                .line("Clean Code", 3500, 1)
                .discount(tenPercentOff)
                .build();
        assertThat(invoice.customer()).isEqualTo("Ann");
        assertThat(invoice.lines()).hasSize(2);
        assertThat(invoice.subtotalCents()).isEqualTo(6500);
        assertThat(invoice.totalCents()).isEqualTo(5850);

        Invoice noDiscount = Invoice.builder().customer("Bob").line("Dune", 1500, 1).build();
        assertThat(noDiscount.totalCents()).as("без discount() скидки нет").isEqualTo(1500);

        assertThatThrownBy(() -> Invoice.builder().line("Dune", 1500, 1).build())
                .as("без покупателя").isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> Invoice.builder().customer("Ann").build())
                .as("без строк").isInstanceOf(IllegalStateException.class);
    }

    private static Invoice sample() {
        return Invoice.builder().customer("Ann").line("Dune", 1500, 2).line("SPQR", 2800, 1)
                .discount(price -> price - 800).build();
    }

    @Test
    @DisplayName("Шаг 4 · шаблонный метод: CSV и Markdown")
    void step04_templateMethod() {
        assertThat(new CsvInvoiceExporter().export(sample())).isEqualTo("""
                title;price;quantity;amount
                Dune;15.00;2;30.00
                SPQR;28.00;1;28.00
                TOTAL;;;50.00""");
        assertThat(new MarkdownInvoiceExporter().export(sample())).as("готовый наследник работает с твоим export").isEqualTo("""
                | Book | Qty | Amount |
                |---|---|---|
                | Dune | 2 | 30.00 |
                | SPQR | 1 | 28.00 |
                **Total for Ann: 50.00**""");
    }

    @Test
    @DisplayName("Шаг 5 · адаптер старой платёжной библиотеки")
    void step05_adapter() {
        LegacyPaymentGateway gateway = new LegacyPaymentGateway();
        PaymentProcessor payments = new LegacyPaymentAdapter(gateway);

        assertThat(payments.pay("ACC-100", 1250)).isEqualTo(PaymentResult.APPROVED);
        assertThat(gateway.lastAccount()).isEqualTo("ACC-100");
        assertThat(gateway.lastAmountRub()).as("библиотека ждёт рубли").isCloseTo(12.5, within(1e-9));

        assertThat(payments.pay("ACC-EMPTY", 100)).isEqualTo(PaymentResult.DECLINED_INSUFFICIENT_FUNDS);
        assertThat(payments.pay("12345", 100)).isEqualTo(PaymentResult.DECLINED_INVALID_ACCOUNT);
        assertThat(payments.pay("ACC-BROKEN", 100)).isEqualTo(PaymentResult.ERROR);

        int callsBefore = gateway.calls();
        assertThatThrownBy(() -> payments.pay("ACC-100", 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> payments.pay("ACC-100", -500)).isInstanceOf(IllegalArgumentException.class);
        assertThat(gateway.calls()).as("неправильную сумму в банк не отправляем").isEqualTo(callsBefore);
    }
}
