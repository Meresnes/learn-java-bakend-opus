package course.ch09.layers.service;

import course.ch09.layers.api.CreateOrderRequest;
import course.ch09.layers.api.OrderResponse;
import course.ch09.layers.repository.OrderRepository;

/**
 * УРОК 1, ШАГ 1. Сервис заказов: здесь живёт бизнес-логика.
 *
 * Теория и задания: chapters/09-architecture/theory/01-layers.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*LayersTest.step01*"
 *
 * Поля, константы и вспомогательные методы добавляешь сам.
 */
public class OrderService {

    public OrderService(OrderRepository orders) {
        // твой код здесь ↓
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. placeOrder — оформить заказ.
    // ════════════════════════════════════════════════════════════════
    public OrderResponse placeOrder(CreateOrderRequest request) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. getOrder — данные заказа по id.
    // ════════════════════════════════════════════════════════════════
    public OrderResponse getOrder(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
