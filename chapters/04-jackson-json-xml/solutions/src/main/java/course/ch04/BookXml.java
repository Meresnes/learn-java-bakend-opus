package course.ch04;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.Objects;

/**
 * Книга для XML-обмена.
 */
@JacksonXmlRootElement(localName = "book")
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookXml {

    @JacksonXmlProperty(isAttribute = true)
    private String id;
    private String title;
    private String author;
    private int year;
    @JacksonXmlProperty(localName = "price-cents")
    private long priceCents;

    public BookXml() {
    }

    public BookXml(String id, String title, String author, int year, long priceCents) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.priceCents = priceCents;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public long getPriceCents() { return priceCents; }
    public void setPriceCents(long priceCents) { this.priceCents = priceCents; }

    @Override
    public boolean equals(Object o) {
        return o instanceof BookXml other
                && year == other.year
                && priceCents == other.priceCents
                && Objects.equals(id, other.id)
                && Objects.equals(title, other.title)
                && Objects.equals(author, other.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, author, year, priceCents);
    }

    @Override
    public String toString() {
        return "BookXml{" + id + ", " + title + ", " + author + ", " + year + ", " + priceCents + "}";
    }
}
