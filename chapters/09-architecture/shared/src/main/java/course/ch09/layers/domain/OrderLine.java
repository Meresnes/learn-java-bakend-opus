package course.ch09.layers.domain;

/** Готовый код. Строка заказа: товар, количество, цена за штуку в копейках. */
public record OrderLine(String sku, int quantity, long priceCents) {

    public long amountCents() {
        return priceCents * quantity;
    }
}
