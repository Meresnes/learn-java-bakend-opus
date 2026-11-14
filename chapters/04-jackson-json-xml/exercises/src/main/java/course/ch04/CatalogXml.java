package course.ch04;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Каталог библиотеки для XML-обмена.
 *
 * УРОК 4, ШАГИ 1–2. Добавь аннотации Jackson, чтобы XML получился таким, как описано в уроке.
 * Поля, конструкторы и методы менять не нужно.
 */
public class CatalogXml {
    private String library;
    private LocalDate exportedOn;
    private List<BookXml> books = new ArrayList<>();

    public CatalogXml() {
    }

    public CatalogXml(String library, LocalDate exportedOn, List<BookXml> books) {
        this.library = library;
        this.exportedOn = exportedOn;
        this.books = new ArrayList<>(books);
    }

    public String getLibrary() { return library; }
    public void setLibrary(String library) { this.library = library; }
    public LocalDate getExportedOn() { return exportedOn; }
    public void setExportedOn(LocalDate exportedOn) { this.exportedOn = exportedOn; }
    public List<BookXml> getBooks() { return books; }
    public void setBooks(List<BookXml> books) { this.books = books; }

    @Override
    public boolean equals(Object o) {
        return o instanceof CatalogXml other
                && Objects.equals(library, other.library)
                && Objects.equals(exportedOn, other.exportedOn)
                && Objects.equals(books, other.books);
    }

    @Override
    public int hashCode() {
        return Objects.hash(library, exportedOn, books);
    }

    @Override
    public String toString() {
        return "CatalogXml{" + library + ", " + exportedOn + ", " + books + "}";
    }
}
