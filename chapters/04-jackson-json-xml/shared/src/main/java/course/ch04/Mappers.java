package course.ch04;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Готовый код. Настроенные мапперы главы: даты пишутся строкой в формате ISO (2026-01-05).
 *
 * <p>Маппер создаётся один раз и переиспользуется: после настройки он потокобезопасен,
 * а создавать его заново на каждый вызов дорого.
 */
public final class Mappers {

    private static final ObjectMapper JSON = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final XmlMapper XML = XmlMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();

    public static ObjectMapper json() {
        return JSON;
    }

    public static XmlMapper xml() {
        return XML;
    }

    private Mappers() {
    }
}
