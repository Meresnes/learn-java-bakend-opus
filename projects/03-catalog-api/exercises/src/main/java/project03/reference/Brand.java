package project03.reference;

/**
 * Бренд — строка таблицы brands.
 *
 * МИНИ-ПРОЕКТ 3, ЭТАП 2. Сделай класс сущностью JPA (аннотации добавляешь сам).
 * Описание этапа: projects/03-catalog-api/README.md → «Этап 2»
 */
public class Brand {

    private Long id;

    private String name;

    protected Brand() {
    }

    public Brand(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "Brand{" + id + ", " + name + "}";
    }
}
