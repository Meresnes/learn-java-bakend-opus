package project02;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Файл обмена целиком.
 */
@JacksonXmlRootElement(localName = "catalog")
public class CatalogXml {

    @JacksonXmlProperty(isAttribute = true)
    private LocalDate exportedOn;

    @JacksonXmlElementWrapper(localName = "publishers")
    @JacksonXmlProperty(localName = "publisher")
    private List<PublisherXml> publishers = new ArrayList<>();

    @JacksonXmlElementWrapper(localName = "books")
    @JacksonXmlProperty(localName = "book")
    private List<BookXml> books = new ArrayList<>();

    public CatalogXml() {
    }

    public CatalogXml(LocalDate exportedOn, List<PublisherXml> publishers, List<BookXml> books) {
        this.exportedOn = exportedOn;
        this.publishers = new ArrayList<>(publishers);
        this.books = new ArrayList<>(books);
    }

    public LocalDate getExportedOn() { return exportedOn; }
    public void setExportedOn(LocalDate exportedOn) { this.exportedOn = exportedOn; }
    public List<PublisherXml> getPublishers() { return publishers; }
    public void setPublishers(List<PublisherXml> publishers) { this.publishers = publishers; }
    public List<BookXml> getBooks() { return books; }
    public void setBooks(List<BookXml> books) { this.books = books; }
}
