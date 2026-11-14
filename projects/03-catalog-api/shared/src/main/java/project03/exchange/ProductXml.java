package project03.exchange;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.Objects;

/**
 * Готовый код. Товар в файле обмена.
 *
 * В файле нет идентификаторов из базы: товар узнаётся по артикулу (sku), бренд — по названию,
 * категория — по коду. Это бизнес-ключи (мини-проект 2). Поля обёрточных типов: если элемента
 * в файле нет, поле равно null, и это можно проверить.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"sku", "name", "description", "brand", "category", "priceCents", "stock"})
public class ProductXml {

    @JacksonXmlProperty(isAttribute = true)
    private String sku;

    private String name;
    private String description;
    private String brand;
    private String category;
    private Long priceCents;
    private Integer stock;

    public ProductXml() {
    }

    public ProductXml(String sku, String name, String description, String brand, String category,
                      Long priceCents, Integer stock) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.brand = brand;
        this.category = category;
        this.priceCents = priceCents;
        this.stock = stock;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Long getPriceCents() { return priceCents; }
    public void setPriceCents(Long priceCents) { this.priceCents = priceCents; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    @Override
    public boolean equals(Object o) {
        return o instanceof ProductXml p
                && Objects.equals(sku, p.sku) && Objects.equals(name, p.name)
                && Objects.equals(description, p.description) && Objects.equals(brand, p.brand)
                && Objects.equals(category, p.category) && Objects.equals(priceCents, p.priceCents)
                && Objects.equals(stock, p.stock);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku, name, description, brand, category, priceCents, stock);
    }

    @Override
    public String toString() {
        return "ProductXml{" + sku + ", " + name + "}";
    }
}
