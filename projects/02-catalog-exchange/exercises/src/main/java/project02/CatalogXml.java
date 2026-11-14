package project02;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Файл обмена целиком.
 *
 * ЭТАП 4. Добавь аннотации Jackson, чтобы файл обмена выглядел, как описано в README.
 * Поля, конструкторы и методы менять не нужно.
 */
public class CatalogXml {
    private LocalDate exportedOn;
    private List<PublisherXml> publishers = new ArrayList<>();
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
