package project03.product;

/**
 * Готовый код. Условия поиска товаров. Любое поле может быть null — тогда это условие не применяется.
 *
 * @param q        часть названия товара, без учёта регистра
 * @param category код категории, точное совпадение
 */
public record ProductFilter(String q, String category) {

    public static ProductFilter none() {
        return new ProductFilter(null, null);
    }
}
