package course.ch01.exceptions;

// ════════════════════════════════════════════════════════════════
// ШАГ 1. BookNotFoundException — своё исключение «книга не найдена».
// ════════════════════════════════════════════════════════════════
public class BookNotFoundException extends LibraryException {

    public BookNotFoundException(String bookId) {
        super("ШАГ 1 ещё не сделан"); // твой код здесь: замени эту строку
    }

    public String getBookId() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
