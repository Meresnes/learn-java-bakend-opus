package hub.catalog;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Файл обмена каталогом (этап 6):
 * <pre>{@code
 * <catalog>
 *   <book isbn="9780441013593">
 *     <title>Dune</title>
 *     <publishedYear>1965</publishedYear>
 *     <totalCopies>2</totalCopies>
 *     <authors><author>Frank Herbert</author></authors>
 *   </book>
 * </catalog>
 * }</pre>
 */
@JacksonXmlRootElement(localName = "catalog")
public class CatalogXml {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "book")
    private List<BookXml> books = new ArrayList<>();

    public CatalogXml() {
    }

    public CatalogXml(List<BookXml> books) {
        this.books = new ArrayList<>(books);
    }

    public List<BookXml> getBooks() { return books; }
    public void setBooks(List<BookXml> books) { this.books = books == null ? new ArrayList<>() : books; }

    @JsonPropertyOrder({"isbn", "title", "publishedYear", "totalCopies", "authors"})
    public static class BookXml {

        @JacksonXmlProperty(isAttribute = true)
        private String isbn;
        private String title;
        private Integer publishedYear;
        private Integer totalCopies;

        @JacksonXmlElementWrapper(localName = "authors")
        @JacksonXmlProperty(localName = "author")
        private List<String> authors = new ArrayList<>();

        public BookXml() {
        }

        public BookXml(String isbn, String title, Integer publishedYear, Integer totalCopies, List<String> authors) {
            this.isbn = isbn;
            this.title = title;
            this.publishedYear = publishedYear;
            this.totalCopies = totalCopies;
            this.authors = new ArrayList<>(authors);
        }

        public String getIsbn() { return isbn; }
        public void setIsbn(String isbn) { this.isbn = isbn; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getPublishedYear() { return publishedYear; }
        public void setPublishedYear(Integer publishedYear) { this.publishedYear = publishedYear; }
        public Integer getTotalCopies() { return totalCopies; }
        public void setTotalCopies(Integer totalCopies) { this.totalCopies = totalCopies; }
        public List<String> getAuthors() { return authors; }
        public void setAuthors(List<String> authors) { this.authors = authors == null ? new ArrayList<>() : authors; }
    }
}
