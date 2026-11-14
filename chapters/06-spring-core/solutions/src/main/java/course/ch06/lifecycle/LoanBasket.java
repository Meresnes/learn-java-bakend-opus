package course.ch06.lifecycle;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** ЭТАЛОН к уроку 4, шаг 2. Корзина книг одного читателя: у каждого своя. */
@Component
@Scope("prototype")
public class LoanBasket {

    private final List<String> isbns = new ArrayList<>();

    public void add(String isbn) {
        isbns.add(isbn);
    }

    public List<String> items() {
        return List.copyOf(isbns);
    }
}
