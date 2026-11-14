package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

/** ЭТАЛОН к уроку 1. */
public class JsonBasics {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // ШАГ 1
    public static String toJson(Book book) throws JsonProcessingException {
        return MAPPER.writeValueAsString(book);
    }

    // ШАГ 2
    public static Book fromJson(String json) throws JsonProcessingException {
        return MAPPER.readValue(json, Book.class);
    }

    // ШАГ 3
    public static List<Book> readBooks(String json) throws JsonProcessingException {
        return MAPPER.readValue(json, new TypeReference<List<Book>>() { });
    }

    // ШАГ 4
    public static ObjectMapper createMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    // ШАГ 5
    public static Book parseBook(String json) {
        try {
            return MAPPER.readValue(json, Book.class);
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot read book from JSON", e);
        }
    }
}
