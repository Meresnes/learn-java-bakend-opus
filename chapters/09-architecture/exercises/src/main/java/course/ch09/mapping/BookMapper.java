package course.ch09.mapping;

import java.util.List;

/**
 * УРОК 2, ШАГ 1. Маппер, написанный вручную.
 *
 * Теория и задания: chapters/09-architecture/theory/02-mapping.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*MappingTest.step01*"
 */
public final class BookMapper {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. toResponse — книга → DTO ответа.
    // ════════════════════════════════════════════════════════════════
    public static BookResponse toResponse(Book book) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. toResponses — список книг → список DTO.
    // ════════════════════════════════════════════════════════════════
    public static List<BookResponse> toResponses(List<Book> books) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    private BookMapper() {
    }
}
