package course.ch01.exceptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Урок 5. Склад книг: bookId → количество свободных экземпляров.
 */
public class Library {

    private final Map<String, Integer> stock = new HashMap<>();

    public Library(Map<String, Integer> initialStock) {
        stock.putAll(initialStock);
    }

    public int available(String bookId) {
        return stock.getOrDefault(bookId, 0);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. borrow — выдать книгу.
    // ════════════════════════════════════════════════════════════════
    public void borrow(String bookId) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. giveBack — вернуть книгу.
    // ════════════════════════════════════════════════════════════════
    public void giveBack(String bookId) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. tryBorrow — выдача без исключений: true или false.
    // ════════════════════════════════════════════════════════════════
    public boolean tryBorrow(String bookId) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }
}
