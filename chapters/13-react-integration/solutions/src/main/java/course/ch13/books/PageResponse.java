package course.ch13.books;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

/** Страница списка (эталон). */
public record PageResponse<T>(
        @Schema(requiredMode = REQUIRED) List<T> items,
        @Schema(requiredMode = REQUIRED, description = "Номер страницы, с нуля") int page,
        @Schema(requiredMode = REQUIRED) int size,
        @Schema(requiredMode = REQUIRED) long totalElements,
        @Schema(requiredMode = REQUIRED) int totalPages) {
}
