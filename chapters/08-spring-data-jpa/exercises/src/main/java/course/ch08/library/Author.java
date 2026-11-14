package course.ch08.library;

import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.List;

/**
 * Автор — строка таблицы authors.
 *
 * УРОК 1, ШАГ 1. Сделай класс сущностью JPA (аннотации добавляешь сам).
 * Теория и задания: chapters/08-spring-data-jpa/theory/01-entities-repositories.md
 */
public class Author {

    private Long id;

    private String name;

    private String country;

    // ════════════════════════════════════════════════════════════════
    // УРОК 2, ШАГ 1. Связь «автор → его книги». Пока поле не хранится в базе (@Transient).
    // ════════════════════════════════════════════════════════════════
    @Transient
    private List<Book> books = new ArrayList<>();

    protected Author() {
        // нужен Hibernate: он создаёт объект пустым, а потом заполняет поля
    }

    public Author(String name, String country) {
        this.name = name;
        this.country = country;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public List<Book> getBooks() { return books; }

    @Override
    public String toString() {
        return "Author{" + id + ", " + name + "}";
    }
}
