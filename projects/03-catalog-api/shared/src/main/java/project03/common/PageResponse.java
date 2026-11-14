package project03.common;

import java.util.List;

/**
 * Готовый код. Одна страница списка в ответе API.
 *
 * Объект Page из Spring Data наружу не отдают: в его JSON много служебных полей, и формат
 * меняется между версиями Spring. Свой DTO страницы — стабильный контракт для фронтенда.
 *
 * @param items         записи этой страницы
 * @param page          номер страницы, с нуля
 * @param size          размер страницы
 * @param totalElements сколько записей всего (на всех страницах)
 * @param totalPages    сколько всего страниц
 */
public record PageResponse<T>(List<T> items, int page, int size, long totalElements, int totalPages) {
}
