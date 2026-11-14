package course.ch09.layers.service;

import course.ch09.layers.api.CreateOrderRequest;
import course.ch09.layers.api.LineRequest;
import course.ch09.layers.api.OrderResponse;
import course.ch09.layers.domain.Order;
import course.ch09.layers.domain.OrderLine;
import course.ch09.layers.repository.OrderRepository;

import java.util.List;
import java.util.NoSuchElementException;

/** ЭТАЛОН к уроку 1, шаги 1 и 3. Вся бизнес-логика заказов — здесь. */
public class OrderService {

    static final long DISCOUNT_THRESHOLD_CENTS = 10_000;
    static final int DISCOUNT_PERCENT = 10;

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    public OrderResponse placeOrder(CreateOrderRequest request) {
        validate(request);
        List<OrderLine> lines = request.lines().stream()
                .map(line -> new OrderLine(line.sku(), line.quantity(), line.priceCents()))
                .toList();
        Order order = orders.save(new Order(request.customer().strip(), lines));
        return toResponse(order);
    }

    public OrderResponse getOrder(long id) {
        return orders.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
    }

    private static void validate(CreateOrderRequest request) {
        if (request.customer() == null || request.customer().isBlank()) {
            throw new IllegalArgumentException("Customer is required");
        }
        if (request.lines() == null || request.lines().isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one line");
        }
        for (LineRequest line : request.lines()) {
            if (line.quantity() <= 0 || line.priceCents() < 0) {
                throw new IllegalArgumentException("Invalid line: " + line);
            }
        }
    }

    // Перекладывание в DTO — забота сервиса, а не предметной области (шаг 3).
    private OrderResponse toResponse(Order order) {
        long subtotal = order.subtotalCents();
        long discount = subtotal >= DISCOUNT_THRESHOLD_CENTS ? subtotal * DISCOUNT_PERCENT / 100 : 0;
        return new OrderResponse(order.getId(), order.getCustomer(), subtotal, discount,
                subtotal - discount, order.getStatus().name());
    }
}
