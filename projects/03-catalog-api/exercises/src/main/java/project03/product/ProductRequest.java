package project03.product;

/**
 * Данные товара в запросах POST и PUT.
 *
 * МИНИ-ПРОЕКТ 3, ЭТАП 5. Добавь правила проверки полей (аннотации добавляешь сам).
 * Описание этапа: projects/03-catalog-api/README.md → «Этап 5»
 *
 * Поля обёрточных типов (Long, Integer): если поле не пришло в JSON, оно равно null,
 * и это можно проверить. Состав и порядок полей не меняй: их используют тесты.
 */
public record ProductRequest(
        String sku,
        String name,
        String description,
        Long brandId,
        Long categoryId,
        Long priceCents,
        Integer stock) {
}
