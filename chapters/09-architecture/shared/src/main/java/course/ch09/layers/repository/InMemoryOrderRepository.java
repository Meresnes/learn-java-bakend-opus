package course.ch09.layers.repository;

import course.ch09.layers.domain.Order;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Готовый код. Хранилище заказов в памяти. */
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<Long, Order> orders = new HashMap<>();
    private long sequence;

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            order.assignId(++sequence);
        }
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }
}
