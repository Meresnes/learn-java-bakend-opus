package course.ch09.mapping;

/**
 * Готовый код. DTO ответа: автор — одной строкой с именем, цена — строкой в рублях ("35.00").
 */
public record BookResponse(Long id, String title, String authorName, String price, int year) {
}
