package project03.product;

import project03.reference.Brand;
import project03.reference.Category;

/**
 * Товар — строка таблицы products.
 *
 * МИНИ-ПРОЕКТ 3, ЭТАП 2. Сделай класс сущностью JPA со связями с брендом и категорией
 * (аннотации добавляешь сам).
 * Описание этапа: projects/03-catalog-api/README.md → «Этап 2»
 */
public class Product {

    private Long id;

    private String sku;

    private String name;

    private String description;

    private Brand brand;

    private Category category;

    private long priceCents;

    private int stock;

    protected Product() {
    }

    public Product(String sku, String name, String description, Brand brand, Category category,
                   long priceCents, int stock) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.brand = brand;
        this.category = category;
        this.priceCents = priceCents;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public long getPriceCents() { return priceCents; }
    public void setPriceCents(long priceCents) { this.priceCents = priceCents; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return "Product{" + id + ", " + sku + "}";
    }
}
