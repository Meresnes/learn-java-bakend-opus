package course.ch07.errors;

/** Готовый код. Запрос противоречит текущему состоянию данных (например, e-mail уже занят). В ответе API это статус 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
