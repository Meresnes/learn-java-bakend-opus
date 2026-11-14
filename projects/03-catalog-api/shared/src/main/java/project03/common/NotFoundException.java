package project03.common;

/** Готовый код. Запрошенной записи нет. В API превращается в 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
