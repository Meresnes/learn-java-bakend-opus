package course.ch01.objects;

import java.util.List;

public record Order(String id, List<String> items) {

    public Order {
        items = List.copyOf(items);
    }
}
