package course.ch09.layers.web;

import course.ch09.layers.api.CreateOrderRequest;
import course.ch09.layers.api.OrderResponse;
import course.ch09.layers.service.OrderService;

/**
 * ЭТАЛОН к уроку 1, шаг 2. «Тонкий» контроллер: принимает запрос, зовёт сервис, отдаёт DTO.
 * (В Spring здесь были бы @RestController и @PostMapping — в этой главе Spring не нужен.)
 */
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    public OrderResponse create(CreateOrderRequest request) {
        return orders.placeOrder(request);
    }

    public OrderResponse get(long id) {
        return orders.getOrder(id);
    }
}
