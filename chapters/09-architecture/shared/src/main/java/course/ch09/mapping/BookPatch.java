package course.ch09.mapping;

/**
 * Готовый код. DTO частичного изменения книги (HTTP PATCH): null в поле значит «не менять».
 */
public record BookPatch(String title, Long priceCents, Integer year) {
}
