package course.ch09.layers.domain;

import java.util.List;

/**
 * Заказ — объект предметной области. Ничего не знает ни о web, ни о DTO, ни о хранилище.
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

    public Long getId() { return id; }
    public String getCustomer() { return customer; }
    public List<OrderLine> getLines() { return lines; }
    public OrderStatus getStatus() { return status; }
}
