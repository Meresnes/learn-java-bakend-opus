package project03.product;

/**
 * Готовый код. Товар в ответе API.
 *
 * Идентификаторы бренда и категории нужны фронтенду для формы редактирования (выпадающие списки),
 * а название бренда и код категории — для показа в таблице без лишних запросов.
 */
public record ProductResponse(
        long id,
        String sku,
        String name,
        String description,
        long brandId,
        String brandName,
        long categoryId,
        String categoryCode,
        long priceCents,
        int stock) {
}
