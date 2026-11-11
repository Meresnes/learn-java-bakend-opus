package course.ch01.exceptions;

/** Готовый код. CHECKED-исключение (extends Exception): компилятор заставит его обработать. */
public class InvalidConfigException extends Exception {

    public InvalidConfigException(String message) {
        super(message);
    }

    public InvalidConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
