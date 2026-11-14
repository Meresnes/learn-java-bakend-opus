package course.ch07.errors;

/** Готовый код. Запрошенного объекта нет. В ответе API это статус 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
