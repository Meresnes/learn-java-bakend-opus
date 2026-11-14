package course.ch06.manual;

import course.ch06.domain.BookRepository;
import course.ch06.domain.Notifier;

/**
 * УРОК 1, ШАГ 1. Выдача книги.
 *
 * Теория и задания: chapters/06-spring-core/theory/01-dependency-injection.md
 * Проверка шага:    ./gradlew :ch06-spring-core:test --tests "*ManualDiTest.step01*"
 */
public class BorrowService {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. Конструктор — получить зависимости.
    // ════════════════════════════════════════════════════════════════
    public BorrowService(BookRepository books, Notifier notifier) {
        // твой код здесь ↓
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. borrow — выдать книгу читателю.
    // ════════════════════════════════════════════════════════════════
    public void borrow(String isbn, String member) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
