package course.ch09.layers.repository;

import course.ch09.layers.domain.Order;

import java.util.Optional;

/** Готовый код. Хранилище заказов. */
public interface OrderRepository {

    /** Сохраняет заказ; новому заказу выдаёт id. */
    Order save(Order order);

    Optional<Order> findById(long id);
}
