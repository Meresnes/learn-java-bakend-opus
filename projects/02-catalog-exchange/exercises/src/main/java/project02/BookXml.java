package project02;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Книга в файле обмена. Издательство указано кодом, цена — в рублях.
 *
 * ЭТАП 4. Добавь аннотации Jackson, чтобы книга в XML выглядела, как описано в README.
 * Поля, конструкторы и методы менять не нужно.
 */
public class BookXml {
    private String isbn;
    private String title;
    private String publisher;
    private Integer year;
    private BigDecimal price;

    public BookXml() {
    }

    public BookXml(String isbn, String title, String publisher, Integer year, BigDecimal price) {
        this.isbn = isbn;
        this.title = title;
        this.publisher = publisher;
        this.year = year;
        this.price = price;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public boolean equals(Object o) {
        return o instanceof BookXml other
                && Objects.equals(isbn, other.isbn)
                && Objects.equals(title, other.title)
                && Objects.equals(publisher, other.publisher)
                && Objects.equals(year, other.year)
                && Objects.equals(price, other.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn, title, publisher, year, price);
    }

    @Override
    public String toString() {
        return "BookXml{" + isbn + ", " + title + ", " + publisher + ", " + year + ", " + price + "}";
    }
}
