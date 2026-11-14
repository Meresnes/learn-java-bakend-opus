package project02;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Готовый код. XmlMapper для файлов обмена: заголовок {@code <?xml ...?>}, отступы, даты строкой ГГГГ-ММ-ДД.
 */
public final class Xml {

    private static final XmlMapper MAPPER = XmlMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true)
            .build();

    public static XmlMapper mapper() {
        return MAPPER;
    }

    private Xml() {
    }
}
