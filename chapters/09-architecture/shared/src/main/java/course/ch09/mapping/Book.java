package course.ch09.mapping;

/**
 * Готовый код. Книга в стиле JPA-сущности. Поле internalNote — служебное, наружу его отдавать нельзя.
 */
public class Book {

    private Long id;
    private String title;
    private Author author;
    private long priceCents;
    private int year;
    private String internalNote;

    public Book() {
    }

    public Book(Long id, String title, Author author, long priceCents, int year, String internalNote) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.priceCents = priceCents;
        this.year = year;
        this.internalNote = internalNote;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
    public long getPriceCents() { return priceCents; }
    public void setPriceCents(long priceCents) { this.priceCents = priceCents; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getInternalNote() { return internalNote; }
    public void setInternalNote(String internalNote) { this.internalNote = internalNote; }
}
