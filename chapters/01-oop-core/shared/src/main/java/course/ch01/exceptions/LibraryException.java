package course.ch01.exceptions;

/** Готовый код. Базовое (unchecked) исключение доменной области «библиотека». */
public class LibraryException extends RuntimeException {

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
