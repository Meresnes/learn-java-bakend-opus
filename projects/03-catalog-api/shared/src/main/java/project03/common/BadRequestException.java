package project03.common;

/**
 * Готовый код. Запрос составлен неверно, хотя каждое поле по отдельности допустимо:
 * ссылка на несуществующий бренд, сортировка по неизвестному полю. В API превращается в 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
