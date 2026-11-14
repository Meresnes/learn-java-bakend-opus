package project02;

/** Готовый код. Непроверяемое исключение «файл обмена не удалось прочитать или записать». */
public class DataFormatException extends RuntimeException {

    public DataFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
