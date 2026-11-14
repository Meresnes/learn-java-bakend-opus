package course.ch10.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Готовый код урока 3. Тесты к нему пишешь ты.
 *
 * <ul>
 *   <li>{@code GET /api/books/{id}} — 200 и книга в JSON ({@code id}, {@code title}, {@code author});
 *       нет книги — 404 в формате ProblemDetail, в {@code detail} есть id;</li>
 *   <li>{@code POST /api/books} с {@code {"title": ..., "author": ...}} — 201, созданная книга в теле,
 *       её адрес {@code /api/books/{id}} в заголовке Location; пустые название или автор — 400,
 *       и сервис не вызывается.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDto> get(@PathVariable long id) {
        return service.find(id).map(ResponseEntity::ok).orElse(ResponseEntity.ok().build());
    }

    @PostMapping
    public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest request) {
        BookDto created = service.create(request);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }
}
