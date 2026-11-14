package course.ch10.web;

import jakarta.validation.constraints.NotBlank;

/** Готовый код урока 3. Тело запроса POST /api/books. */
public record CreateBookRequest(@NotBlank String title, @NotBlank String author) {
}
