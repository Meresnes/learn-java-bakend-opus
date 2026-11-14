package course.ch06.lifecycle;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Корзина книг, которые читатель собирается взять.
 *
 * УРОК 4, ШАГ 2. ИСПРАВЬ: у всех читателей оказывается одна корзина на всех. Код методов менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/04-profiles-lifecycle.md
 */
@Component
public class LoanBasket {

    private final List<String> isbns = new ArrayList<>();

    public void add(String isbn) {
        isbns.add(isbn);
    }

    public List<String> items() {
        return List.copyOf(isbns);
    }
}
