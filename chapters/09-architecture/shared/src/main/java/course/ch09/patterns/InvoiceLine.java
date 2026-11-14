package course.ch09.patterns;

/** Готовый код. Строка счёта: название, цена за штуку в копейках, количество. */
public record InvoiceLine(String title, long priceCents, int quantity) {

    public long amountCents() {
        return priceCents * quantity;
    }
}
