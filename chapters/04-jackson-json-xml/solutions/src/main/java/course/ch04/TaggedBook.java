package course.ch04;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Книга с тегами для XML-обмена.
 */
@JacksonXmlRootElement(localName = "book")
public class TaggedBook {

    private String title;
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "tag")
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
