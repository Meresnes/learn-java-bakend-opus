package course.ch09.layers.web;

import course.ch09.layers.api.CreateOrderRequest;
import course.ch09.layers.domain.Order;
import course.ch09.layers.domain.OrderLine;
import course.ch09.layers.repository.OrderRepository;

import java.util.List;

/**
 * Контроллер заказов. (В Spring здесь были бы @RestController и @PostMapping — в этой главе Spring не нужен.)
 *
 * УРОК 1, ШАГ 2. ИСПРАВЬ: контроллер делает чужую работу.
 * Теория и задания: chapters/09-architecture/theory/01-layers.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*LayersTest.step02*"
 *
 * Конструктор, поля и методы можно менять как угодно: тесты этот класс не создают.
 */
public class OrderController {

    private final OrderRepository orders;

    public OrderController(OrderRepository orders) {
        this.orders = orders;
    }

    public Order create(CreateOrderRequest request) {
        if (request.customer() == null || request.customer().isBlank()) {
            throw new IllegalArgumentException("Customer is required");
        }
        List<OrderLine> lines = request.lines().stream()
                .map(line -> new OrderLine(line.sku(), line.quantity(), line.priceCents()))
                .toList();
        return orders.save(new Order(request.customer(), lines));
    }

    public Order get(long id) {
        return orders.findById(id).orElseThrow();
    }
}
