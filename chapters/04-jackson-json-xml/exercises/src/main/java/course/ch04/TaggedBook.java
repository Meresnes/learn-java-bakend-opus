package course.ch04;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Книга с тегами для XML-обмена.
 *
 * УРОК 4, ШАГ 4. Добавь аннотации Jackson, чтобы XML получился таким, как описано в уроке.
 * Поля, конструкторы и методы менять не нужно.
 */
public class TaggedBook {

    private String title;
    private List<String> tags = new ArrayList<>();

    public TaggedBook() {
    }

    public TaggedBook(String title, List<String> tags) {
        this.title = title;
        this.tags = new ArrayList<>(tags);
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    @Override
    public boolean equals(Object o) {
        return o instanceof TaggedBook other
                && Objects.equals(title, other.title)
                && Objects.equals(tags, other.tags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, tags);
    }

    @Override
    public String toString() {
        return "TaggedBook{" + title + ", " + tags + "}";
    }
}
