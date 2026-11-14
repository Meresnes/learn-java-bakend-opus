package course.ch07.books;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** ЭТАЛОН к уроку 2. */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookStore store;

    public BookController(BookStore store) {
        this.store = store;
    }

    // ШАГИ 1–2
    @GetMapping
    public List<Book> list(@RequestParam(required = false) String author) {
        return author == null ? store.findAll() : store.findByAuthor(author);
    }

    // ШАГ 3
    @GetMapping("/{id}")
    public ResponseEntity<Book> get(@PathVariable long id) {
        return store.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ШАГ 4
    @PostMapping
    public ResponseEntity<Book> create(@RequestBody BookRequest request) {
        Book created = store.create(request);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    // ШАГ 5
    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable long id, @RequestBody BookRequest request) {
        return store.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ШАГ 5
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return store.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
