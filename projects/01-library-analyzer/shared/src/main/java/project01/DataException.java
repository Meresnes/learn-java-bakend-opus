package project01;

/** Готовый код. Ошибка во входных данных: неверный формат файла или несогласованные записи. */
public class DataException extends RuntimeException {

    public DataException(String message) {
        super(message);
    }

    public DataException(String message, Throwable cause) {
        super(message, cause);
    }
}
