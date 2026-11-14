package course.ch08.library;

import jakarta.persistence.Transient;

/**
 * Книга — строка таблицы books.
 *
 * УРОК 2, ШАГ 1. Сделай класс сущностью JPA со связью с автором (аннотации добавляешь сам).
 * Теория и задания: chapters/08-spring-data-jpa/theory/02-relations-queries.md
 */
public class Book {

    private Long id;

    private String title;

    private Genre genre;

    private int year;

    private long priceCents;

    private Author author;

    // ════════════════════════════════════════════════════════════════
    // УРОК 3, ШАГ 1. Число экземпляров. Пока поле не хранится в базе (@Transient).
    // ════════════════════════════════════════════════════════════════
    @Transient
    private int copies = 1;

    protected Book() {
    }

    public Book(String title, Genre genre, int year, long priceCents, Author author) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.priceCents = priceCents;
        this.author = author;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public long getPriceCents() { return priceCents; }
    public void setPriceCents(long priceCents) { this.priceCents = priceCents; }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
    public int getCopies() { return copies; }
    public void setCopies(int copies) { this.copies = copies; }

    @Override
    public String toString() {
        return "Book{" + id + ", " + title + "}";
    }
}
