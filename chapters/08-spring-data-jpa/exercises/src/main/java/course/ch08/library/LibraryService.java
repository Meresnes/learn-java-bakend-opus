package course.ch08.library;

import java.util.List;

/**
 * УРОК 3, ШАГИ 2–4. Сервис библиотеки: операции, которые меняют данные.
 *
 * Теория и задания: chapters/08-spring-data-jpa/theory/03-transactions.md
 * Проверка шага:    ./gradlew :ch08-spring-data-jpa:test --tests "*TransactionsTest.step02*"
 *
 * Класс должен стать бином. Аннотации добавляешь сам.
 */
public class LibraryService {

    private final BookRepository books;

    public LibraryService(BookRepository books) {
        this.books = books;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. borrow — выдать один экземпляр книги.
    // ════════════════════════════════════════════════════════════════
    public void borrow(long bookId) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. restock — добавить экземпляры сразу нескольким книгам.
    // ════════════════════════════════════════════════════════════════
    public void restock(List<Long> bookIds, int amount) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. catalog — каталог строками «Название — Автор».
    // ════════════════════════════════════════════════════════════════
    public List<String> catalog() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }
}
