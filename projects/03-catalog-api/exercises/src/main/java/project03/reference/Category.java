package project03.reference;

/**
 * Категория — строка таблицы categories.
 *
 * МИНИ-ПРОЕКТ 3, ЭТАП 2. Сделай класс сущностью JPA (аннотации добавляешь сам).
 * Описание этапа: projects/03-catalog-api/README.md → «Этап 2»
 */
public class Category {

    private Long id;

    private String code;

    private String name;

    protected Category() {
    }

    public Category(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "Category{" + id + ", " + code + "}";
    }
}
