package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;

/** ЭТАЛОН к уроку 3, шаг 1. */
public class XmlBasics {

    public static String toXml(BookXml book) throws JsonProcessingException {
        return Mappers.xml().writeValueAsString(book);
    }

    public static BookXml fromXml(String xml) throws JsonProcessingException {
        return Mappers.xml().readValue(xml, BookXml.class);
    }
}
