package course.ch09.layers.api;

/** Готовый код. DTO ответа с данными заказа. Суммы в копейках. */
public record OrderResponse(long id, String customer, long subtotalCents, long discountCents,
                            long totalCents, String status) {
}
