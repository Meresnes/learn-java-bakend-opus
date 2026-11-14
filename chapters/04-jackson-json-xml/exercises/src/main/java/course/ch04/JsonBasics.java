package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * УРОК 1. Jackson: объекты ↔ JSON.
 *
 * Теория и задания: chapters/04-jackson-json-xml/theory/01-json-basics.md
 * Проверка шага:    ./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest.step01*"
 */
public class JsonBasics {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. toJson — книга → строка JSON.
    // ════════════════════════════════════════════════════════════════
    public static String toJson(Book book) throws JsonProcessingException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. fromJson — строка JSON → книга.
    // ════════════════════════════════════════════════════════════════
    public static Book fromJson(String json) throws JsonProcessingException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. readBooks — JSON-массив → список книг.
    // ════════════════════════════════════════════════════════════════
    public static List<Book> readBooks(String json) throws JsonProcessingException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. createMapper — маппер, настроенный под даты и лишние поля.
    // ════════════════════════════════════════════════════════════════
    public static ObjectMapper createMapper() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. parseBook — чтение книги без проверяемых исключений.
    // ════════════════════════════════════════════════════════════════
    public static Book parseBook(String json) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
