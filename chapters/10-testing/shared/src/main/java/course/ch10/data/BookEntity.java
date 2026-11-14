package course.ch10.data;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Готовый код урока 4. Книга — строка таблицы books. */
@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String author;

    private int publishedYear;

    private int copies;

    protected BookEntity() {
    }

    public BookEntity(String title, String author, int publishedYear, int copies) {
        this.title = title;
        this.author = author;
        this.publishedYear = publishedYear;
        this.copies = copies;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublishedYear() { return publishedYear; }
    public int getCopies() { return copies; }
    public void setCopies(int copies) { this.copies = copies; }

    @Override
    public String toString() {
        return "BookEntity{" + id + ", " + title + "}";
    }
}
