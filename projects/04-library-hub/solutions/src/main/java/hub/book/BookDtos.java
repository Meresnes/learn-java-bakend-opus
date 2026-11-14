package hub.book;

import hub.author.AuthorDtos.AuthorResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Comparator;
import java.util.List;

public final class BookDtos {

    public record BookRequest(
            @NotBlank @Pattern(regexp = "[0-9]{13}", message = "must be 13 digits") String isbn,
            @NotBlank @Size(max = 300) String title,
            @NotNull @Min(1450) @Max(2100) Integer publishedYear,
            @NotNull @Min(0) Integer totalCopies,
            @NotEmpty List<@NotNull Long> authorIds) {
    }

    public record BookResponse(long id, String isbn, String title, int publishedYear,
                               int totalCopies, int availableCopies, List<AuthorResponse> authors) {

        public static BookResponse of(Book book) {
            return new BookResponse(book.getId(), book.getIsbn(), book.getTitle(), book.getPublishedYear(),
                    book.getTotalCopies(), book.getAvailableCopies(),
                    book.getAuthors().stream()
                            .map(AuthorResponse::of)
                            .sorted(Comparator.comparing(AuthorResponse::name))
                            .toList());
        }
    }

    /** Условия поиска; null — условие не применяется. */
    public record BookFilter(String q, Long authorId, Boolean available) {
    }

    private BookDtos() {
    }
}
