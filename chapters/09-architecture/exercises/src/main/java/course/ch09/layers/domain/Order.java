package course.ch09.layers.domain;

import course.ch09.layers.api.OrderResponse;

import java.util.List;

/**
 * Заказ — объект предметной области.
 */
public class Order {

    private Long id;
    private final String customer;
    private final List<OrderLine> lines;
    private OrderStatus status = OrderStatus.NEW;

    public Order(String customer, List<OrderLine> lines) {
        this.customer = customer;
        this.lines = List.copyOf(lines);
    }

    /** Вызывает хранилище при первом сохранении. */
    public void assignId(long id) {
        this.id = id;
    }

    public long subtotalCents() {
        return lines.stream().mapToLong(OrderLine::amountCents).sum();
    }

    // ════════════════════════════════════════════════════════════════
    // УРОК 1, ШАГ 3. ИСПРАВЬ: предметная область зависит от слоя API.
    // ════════════════════════════════════════════════════════════════
    public OrderResponse toResponse(long discountCents) {
        long subtotal = subtotalCents();
        return new OrderResponse(id, customer, subtotal, discountCents, subtotal - discountCents, status.name());
    }

    public Long getId() { return id; }
    public String getCustomer() { return customer; }
    public List<OrderLine> getLines() { return lines; }
    public OrderStatus getStatus() { return status; }
}
