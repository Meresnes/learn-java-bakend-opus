package course.ch04;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Готовый код. Запись справочника стран (урок 5).
 *
 * <pre>{@code <country code="RU"><name>Russia</name><validFrom>1991-12-25</validFrom></country>}</pre>
 */
@JacksonXmlRootElement(localName = "country")
public class Country {

    @JacksonXmlProperty(isAttribute = true)
    private String code;
    private String name;
    private LocalDate validFrom;

    public Country() {
    }

    public Country(String code, String name, LocalDate validFrom) {
        this.code = code;
        this.name = name;
        this.validFrom = validFrom;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Country other
                && Objects.equals(code, other.code)
                && Objects.equals(name, other.name)
                && Objects.equals(validFrom, other.validFrom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, name, validFrom);
    }

    @Override
    public String toString() {
        return "Country{" + code + ", " + name + ", " + validFrom + "}";
    }
}
