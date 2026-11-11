package course.ch01.exceptions;

import java.util.HashMap;
import java.util.Map;

public class Library {

    private final Map<String, Integer> stock = new HashMap<>();

    public Library(Map<String, Integer> initialStock) {
        stock.putAll(initialStock);
    }

    public int available(String bookId) {
        return stock.getOrDefault(bookId, 0);
    }

    public void borrow(String bookId) {
        requireKnown(bookId);
        int copies = stock.get(bookId);
        if (copies == 0) {
            throw new BookNotAvailableException(bookId);
        }
        stock.put(bookId, copies - 1);
    }

    public void giveBack(String bookId) {
        requireKnown(bookId);
        stock.merge(bookId, 1, Integer::sum);
    }

    public boolean tryBorrow(String bookId) {
        try {
            borrow(bookId);
            return true;
        } catch (LibraryException e) {
            return false;
        }
    }

    private void requireKnown(String bookId) {
        if (!stock.containsKey(bookId)) {
            throw new BookNotFoundException(bookId);
        }
    }
}
