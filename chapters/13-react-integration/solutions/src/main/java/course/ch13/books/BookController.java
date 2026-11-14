package course.ch13.books;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/** API книг (эталон). Логика та же, что в заготовке; добавлены только описания для контракта. */
@RestController
@RequestMapping("/api/books")
@Tag(name = "books")
@Validated
public class BookController {

    private final BookStore store;

    public BookController(BookStore store) {
        this.store = store;
    }

    @GetMapping
    @Operation(operationId = "listBooks", summary = "Страница книг с поиском по названию и автору")
    public PageResponse<BookResponse> list(@RequestParam(required = false) String q,
                                           @RequestParam(defaultValue = "0") @Min(0) int page,
                                           @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        BookStore.Slice slice = store.find(q, page, size);
        int totalPages = (int) Math.ceil((double) slice.total() / size);
        return new PageResponse<>(slice.items().stream().map(BookResponse::of).toList(),
                page, size, slice.total(), totalPages);
    }

    @GetMapping("/{id}")
    @Operation(operationId = "getBook", summary = "Книга по id")
    @ApiResponse(responseCode = "200", description = "Книга")
    @ApiResponse(responseCode = "404", description = "Книги нет",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    public BookResponse get(@PathVariable long id) {
        return store.findById(id).map(BookResponse::of)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    @PostMapping
    @Operation(operationId = "createBook", summary = "Новая книга (только ADMIN)")
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = BookResponse.of(store.add(request.title(), request.author(), request.year()));
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }
}
