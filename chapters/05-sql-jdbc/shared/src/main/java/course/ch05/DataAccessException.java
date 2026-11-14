package course.ch05;

/** Готовый код. Непроверяемое исключение «ошибка при работе с базой данных». */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
