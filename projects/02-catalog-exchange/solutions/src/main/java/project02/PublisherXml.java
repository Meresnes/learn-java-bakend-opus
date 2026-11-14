package project02;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.Objects;

/**
 * Издательство в файле обмена.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PublisherXml {

    @JacksonXmlProperty(isAttribute = true)
    private String code;
    private String name;
    private String country;

    public PublisherXml() {
    }

    public PublisherXml(String code, String name, String country) {
        this.code = code;
        this.name = name;
        this.country = country;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    @Override
    public boolean equals(Object o) {
        return o instanceof PublisherXml other
                && Objects.equals(code, other.code)
                && Objects.equals(name, other.name)
                && Objects.equals(country, other.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, name, country);
    }

    @Override
    public String toString() {
        return "PublisherXml{" + code + ", " + name + ", " + country + "}";
    }
}
