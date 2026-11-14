package course.ch04;

/** Готовый код. Непроверяемое исключение «данные не удалось прочитать или записать». */
public class DataFormatException extends RuntimeException {

    public DataFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
