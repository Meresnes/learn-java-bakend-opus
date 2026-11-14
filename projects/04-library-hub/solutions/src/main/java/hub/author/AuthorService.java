package hub.author;

import hub.author.AuthorDtos.AuthorRequest;
import hub.author.AuthorDtos.AuthorResponse;
import hub.common.Errors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Авторы (этап 3): читать могут все вошедшие, менять — только ADMIN. */
@Service
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authors;

    public AuthorService(AuthorRepository authors) {
        this.authors = authors;
    }

    public List<AuthorResponse> list() {
        return authors.findAllByOrderByNameAsc().stream().map(AuthorResponse::of).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AuthorResponse create(AuthorRequest request) {
        String name = request.name().strip();
        if (authors.existsByName(name)) {
            throw new Errors.Conflict("Author " + name + " already exists");
        }
        return AuthorResponse.of(authors.save(new Author(name)));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AuthorResponse update(long id, AuthorRequest request) {
        Author author = authors.findById(id).orElseThrow(() -> Errors.notFound("Author", id));
        String name = request.name().strip();
        authors.findByName(name)
                .filter(other -> !other.getId().equals(author.getId()))
                .ifPresent(other -> {
                    throw new Errors.Conflict("Author " + name + " already exists");
                });
        author.setName(name);
        return AuthorResponse.of(author);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        if (!authors.existsById(id)) {
            throw Errors.notFound("Author", id);
        }
        if (authors.hasBooks(id)) {
            throw new Errors.Conflict("Author " + id + " has books");
        }
        authors.deleteById(id);
    }
}
