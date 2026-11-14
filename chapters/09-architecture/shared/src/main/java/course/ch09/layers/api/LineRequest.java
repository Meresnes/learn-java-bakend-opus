package course.ch09.layers.api;

/** Готовый код. Строка заказа в запросе. */
public record LineRequest(String sku, int quantity, long priceCents) {
}
