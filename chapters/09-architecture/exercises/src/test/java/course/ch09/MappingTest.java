package course.ch09;

import course.ch09.mapping.Author;
import course.ch09.mapping.Book;
import course.ch09.mapping.BookMapper;
import course.ch09.mapping.BookPatch;
import course.ch09.mapping.BookResponse;
import course.ch09.mapping.BookStructMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 2. Этот файл менять не нужно. */
@DisplayName("Урок 2")
class MappingTest {

    private static Book dune() {
        return new Book(3L, "Dune", new Author("Frank Herbert", "USA"), 1500, 1965, "warehouse B, shelf 4");
    }

    private static Book cleanCode() {
        return new Book(1L, "Clean Code", new Author("Robert Martin", "USA"), 3505, 2008, null);
    }

    /** Реализация маппера, которую сгенерировал MapStruct. */
    private static BookStructMapper struct() {
        return Mappers.getMapper(BookStructMapper.class);
    }

    @Test
    @DisplayName("Шаг 1 · ручной маппер: книга → DTO")
    void step01_manual() {
        assertThat(BookMapper.toResponse(dune()))
                .isEqualTo(new BookResponse(3L, "Dune", "Frank Herbert", "15.00", 1965));
        assertThat(BookMapper.toResponses(List.of(dune(), cleanCode())))
                .extracting(BookResponse::price).containsExactly("15.00", "35.05");
        Book anonymous = new Book(7L, "Beowulf", null, 900, 1000, null);
        assertThat(BookMapper.toResponse(anonymous).authorName()).as("автор неизвестен").isNull();
        assertThat(BookMapper.toResponses(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · MapStruct: книга → DTO")
    void step02_mapstruct() {
        assertThat(struct().toResponse(dune()))
                .isEqualTo(new BookResponse(3L, "Dune", "Frank Herbert", "15.00", 1965));
        assertThat(struct().toResponses(List.of(dune(), cleanCode())))
                .extracting(BookResponse::title, BookResponse::price)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Dune", "15.00"),
                        org.assertj.core.groups.Tuple.tuple("Clean Code", "35.05"));
        Book anonymous = new Book(7L, "Beowulf", null, 900, 1000, null);
        assertThat(struct().toResponse(anonymous).authorName()).isNull();
    }

    @Test
    @DisplayName("Шаг 3 · MapStruct: частичное изменение (PATCH)")
    void step03_patch() {
        Book book = dune();
        struct().applyPatch(new BookPatch(null, 1700L, null), book);
        assertThat(book.getPriceCents()).isEqualTo(1700);
        assertThat(book.getTitle()).as("null в патче — не менять").isEqualTo("Dune");
        assertThat(book.getYear()).isEqualTo(1965);

        struct().applyPatch(new BookPatch("Dune (Deluxe)", null, 2019), book);
        assertThat(book.getTitle()).isEqualTo("Dune (Deluxe)");
        assertThat(book.getYear()).isEqualTo(2019);
        assertThat(book.getPriceCents()).isEqualTo(1700);

        assertThat(book.getId()).as("идентификатор патч не трогает").isEqualTo(3L);
        assertThat(book.getAuthor().getName()).isEqualTo("Frank Herbert");
        assertThat(book.getInternalNote()).isEqualTo("warehouse B, shelf 4");
    }
}
