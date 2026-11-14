package course.ch09.layers.api;

import java.util.List;

/** Готовый код. DTO запроса «оформить заказ». */
public record CreateOrderRequest(String customer, List<LineRequest> lines) {
}
