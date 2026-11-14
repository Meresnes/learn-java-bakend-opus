package hub.book;

import hub.author.Author;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Formula;

import java.util.HashSet;
import java.util.Set;

/** Книга — строка таблицы books, авторы — через book_authors. */
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String isbn;

    private String title;

    private int publishedYear;

    private int totalCopies;

    @ManyToMany
    @JoinTable(name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    @BatchSize(size = 100)           // авторы всей страницы — одним запросом, а не по запросу на книгу
    private Set<Author> authors = new HashSet<>();

    /** Сколько экземпляров сейчас на руках: считается в том же SELECT, что и книга. */
    @Formula("(SELECT count(*) FROM loans l WHERE l.book_id = id AND l.returned_on IS NULL)")
    private int activeLoans;

    protected Book() {
    }

    public Book(String isbn, String title, int publishedYear, int totalCopies, Set<Author> authors) {
        this.isbn = isbn;
        this.title = title;
        this.publishedYear = publishedYear;
        this.totalCopies = totalCopies;
        this.authors = new HashSet<>(authors);
    }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getPublishedYear() { return publishedYear; }
    public void setPublishedYear(int publishedYear) { this.publishedYear = publishedYear; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public Set<Author> getAuthors() { return authors; }
    public void setAuthors(Set<Author> authors) { this.authors = new HashSet<>(authors); }
    public int getActiveLoans() { return activeLoans; }

    public int getAvailableCopies() {
        return Math.max(totalCopies - activeLoans, 0);
    }
}
