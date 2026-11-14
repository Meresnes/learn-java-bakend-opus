package course.ch09.mapping;

/** Готовый код. Автор (класс в стиле JPA-сущности: конструктор без параметров, геттеры и сеттеры). */
public class Author {

    private String name;
    private String country;

    public Author() {
    }

    public Author(String name, String country) {
        this.name = name;
        this.country = country;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}
