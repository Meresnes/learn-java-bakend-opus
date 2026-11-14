package project03.product;

/** Перекладывание товара в DTO ответа. */
final class ProductMapper {

    static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getBrand().getId(),
                product.getBrand().getName(),
                product.getCategory().getId(),
                product.getCategory().getCode(),
                product.getPriceCents(),
                product.getStock());
    }

    private ProductMapper() {
    }
}
