package course.ch04;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Готовый код. Справочник стран целиком (урок 5).
 *
 * <pre>{@code
 * <dictionary name="countries">
 *   <items>
 *     <country code="RU">...</country>
 *   </items>
 * </dictionary>
 * }</pre>
 */
@JacksonXmlRootElement(localName = "dictionary")
public class Dictionary {

    @JacksonXmlProperty(isAttribute = true)
    private String name;

    @JacksonXmlElementWrapper(localName = "items")
    @JacksonXmlProperty(localName = "country")
    private List<Country> items = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Country> getItems() { return items; }
    public void setItems(List<Country> items) { this.items = items; }
}
