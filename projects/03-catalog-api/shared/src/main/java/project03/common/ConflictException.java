package project03.common;

/** Готовый код. Запись противоречит уже существующим (например, занятый артикул). В API превращается в 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
