package course.ch13.books;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Тело POST /api/books — готово. Аннотации проверки springdoc сам переносит в контракт. */
public record CreateBookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotNull @Min(1450) @Max(2100) Integer year) {
}
