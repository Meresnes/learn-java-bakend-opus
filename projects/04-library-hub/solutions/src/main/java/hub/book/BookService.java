package hub.book;

import hub.author.Author;
import hub.author.AuthorRepository;
import hub.book.BookDtos.BookFilter;
import hub.book.BookDtos.BookRequest;
import hub.book.BookDtos.BookResponse;
import hub.common.Errors;
import hub.common.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Книги (этапы 3 и 4). */
@Service
@Transactional(readOnly = true)
public class BookService {

    private static final Set<String> SORTABLE = Set.of("title", "publishedYear");

    private final BookRepository books;
    private final AuthorRepository authors;

    public BookService(BookRepository books, AuthorRepository authors) {
        this.books = books;
        this.authors = authors;
    }

    public PageResponse<BookResponse> search(BookFilter filter, Pageable pageable) {
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by("title");
        for (Sort.Order order : sort) {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new Errors.BadRequest("Cannot sort by '" + order.getProperty() + "', allowed: " + SORTABLE);
            }
        }
        Pageable page = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort.and(Sort.by("id")));
        return PageResponse.of(books.findAll(BookSpecifications.matching(filter), page), BookResponse::of);
    }

    public BookResponse get(long id) {
        return BookResponse.of(books.findById(id).orElseThrow(() -> Errors.notFound("Book", id)));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponse create(BookRequest request) {
        if (books.existsByIsbn(request.isbn())) {
            throw new Errors.Conflict("Book with ISBN " + request.isbn() + " already exists");
        }
        Book book = books.save(new Book(request.isbn(), request.title().strip(), request.publishedYear(),
                request.totalCopies(), authorsOf(request.authorIds())));
        return BookResponse.of(book);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponse update(long id, BookRequest request) {
        Book book = books.findById(id).orElseThrow(() -> Errors.notFound("Book", id));
        books.findByIsbn(request.isbn())
                .filter(other -> !other.getId().equals(book.getId()))
                .ifPresent(other -> {
                    throw new Errors.Conflict("Book with ISBN " + request.isbn() + " already exists");
                });
        if (request.totalCopies() < book.getActiveLoans()) {
            throw new Errors.Conflict("Book " + id + " has " + book.getActiveLoans() + " copies on loan");
        }
        book.setIsbn(request.isbn());
        book.setTitle(request.title().strip());
        book.setPublishedYear(request.publishedYear());
        book.setTotalCopies(request.totalCopies());
        book.setAuthors(authorsOf(request.authorIds()));
        return BookResponse.of(book);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        if (!books.existsById(id)) {
            throw Errors.notFound("Book", id);
        }
        if (books.hasLoans(id)) {
            throw new Errors.Conflict("Book " + id + " has loans");
        }
        books.deleteById(id);
    }

    private Set<Author> authorsOf(List<Long> ids) {
        Set<Long> wanted = new HashSet<>(ids);
        List<Author> found = authors.findAllById(wanted);
        if (found.size() != wanted.size()) {
            Set<Long> foundIds = found.stream().map(Author::getId).collect(Collectors.toSet());
            wanted.removeAll(foundIds);
            throw new Errors.BadRequest("Unknown author(s): " + wanted);
        }
        return new HashSet<>(found);
    }
}
