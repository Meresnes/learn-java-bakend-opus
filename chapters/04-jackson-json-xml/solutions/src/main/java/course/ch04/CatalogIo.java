package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/** ЭТАЛОН к уроку 4, шаги 5–6. */
public class CatalogIo {

    private static final XmlMapper FILE_MAPPER = XmlMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true)
            .build();

    // ШАГ 5
    public static String write(CatalogXml catalog) {
        try {
            return FILE_MAPPER.writeValueAsString(catalog);
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot write catalog", e);
        }
    }

    // ШАГ 6
    public static CatalogXml read(String xml) {
        try {
            return FILE_MAPPER.readValue(xml, CatalogXml.class);
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot read catalog", e);
        }
    }
}
