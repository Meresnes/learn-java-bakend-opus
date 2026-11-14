package course.ch13.books;

import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

/** Книга в ответе API (эталон). Все поля всегда заполнены — так и сказано в контракте. */
public record BookResponse(
        @Schema(requiredMode = REQUIRED, example = "1") long id,
        @Schema(requiredMode = REQUIRED, example = "Dune") String title,
        @Schema(requiredMode = REQUIRED, example = "Frank Herbert") String author,
        @Schema(requiredMode = REQUIRED, example = "1965") int year,
        @Schema(requiredMode = REQUIRED, description = "Можно ли взять книгу прямо сейчас") boolean available) {

    static BookResponse of(Book book) {
        return new BookResponse(book.id(), book.title(), book.author(), book.year(), book.available());
    }
}
