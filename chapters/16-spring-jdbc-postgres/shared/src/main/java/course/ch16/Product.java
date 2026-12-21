package course.ch16;

/** Неизменяемый снимок строки для Java 11. */
public final class Product {
    public final String code;
    public final String name;
    public final int stock;

    public Product(String code, String name, int stock) {
        this.code = code;
        this.name = name;
        this.stock = stock;
    }
}
