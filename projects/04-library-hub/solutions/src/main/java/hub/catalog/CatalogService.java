package hub.catalog;

import hub.author.Author;
import hub.author.AuthorRepository;
import hub.book.Book;
import hub.book.BookRepository;
import hub.catalog.CatalogXml.BookXml;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Выгрузка и загрузка каталога в XML (этап 6). Доступ — только ADMIN (правило в SecurityConfig). */
@Service
public class CatalogService {

    public record ImportResult(int booksCreated, int booksUpdated, int authorsCreated) {
    }

    private static final Pattern ISBN = Pattern.compile("[0-9]{13}");

    private final BookRepository books;
    private final AuthorRepository authors;

    public CatalogService(BookRepository books, AuthorRepository authors) {
        this.books = books;
        this.authors = authors;
    }

    @Transactional(readOnly = true)
    public CatalogXml export() {
        return new CatalogXml(books.findAllByOrderByIsbnAsc().stream()
                .map(b -> new BookXml(b.getIsbn(), b.getTitle(), b.getPublishedYear(), b.getTotalCopies(),
                        b.getAuthors().stream().map(Author::getName).sorted().toList()))
                .toList());
    }

    /** Весь файл в одной транзакции: либо загружается целиком, либо не загружается вовсе. */
    @Transactional
    public ImportResult importCatalog(CatalogXml catalog) {
        List<BookXml> records = catalog.getBooks();
        Map<String, Book> existing = books.findByIsbnIn(records.stream().map(BookXml::getIsbn).filter(Objects::nonNull).toList())
                .stream().collect(Collectors.toMap(Book::getIsbn, Function.identity()));

        List<String> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < records.size(); i++) {
            BookXml record = records.get(i);
            List<String> problems = problems(record, seen, existing.get(record.getIsbn()));
            if (!problems.isEmpty()) {
                String key = record.getIsbn() == null ? "#" + (i + 1) : record.getIsbn();
                errors.add("Book " + key + ": " + String.join(", ", problems));
            }
        }
        if (!errors.isEmpty()) {
            throw new ImportRejectedException(errors);
        }

        Set<String> names = records.stream().flatMap(r -> r.getAuthors().stream()).map(String::strip)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, Author> authorsByName = authors.findByNameIn(names).stream()
                .collect(Collectors.toMap(Author::getName, Function.identity()));
        int authorsCreated = 0;
        for (String name : names) {
            if (!authorsByName.containsKey(name)) {
                authorsByName.put(name, authors.save(new Author(name)));
                authorsCreated++;
            }
        }

        int created = 0;
        int updated = 0;
        for (BookXml record : records) {
            Set<Author> bookAuthors = record.getAuthors().stream().map(String::strip).map(authorsByName::get)
                    .collect(Collectors.toSet());
            String title = record.getTitle().strip();
            Book book = existing.get(record.getIsbn());
            if (book == null) {
                books.save(new Book(record.getIsbn(), title, record.getPublishedYear(), record.getTotalCopies(), bookAuthors));
                created++;
            } else if (!title.equals(book.getTitle()) || book.getPublishedYear() != record.getPublishedYear()
                    || book.getTotalCopies() != record.getTotalCopies() || !book.getAuthors().equals(bookAuthors)) {
                book.setTitle(title);
                book.setPublishedYear(record.getPublishedYear());
                book.setTotalCopies(record.getTotalCopies());
                book.setAuthors(bookAuthors);
                updated++;
            }
        }
        return new ImportResult(created, updated, authorsCreated);
    }

    private static List<String> problems(BookXml record, Set<String> seen, Book existing) {
        List<String> problems = new ArrayList<>();
        if (record.getIsbn() == null || !ISBN.matcher(record.getIsbn()).matches()) {
            problems.add("invalid ISBN");
        } else if (!seen.add(record.getIsbn())) {
            problems.add("duplicate ISBN in file");
        }
        if (record.getTitle() == null || record.getTitle().isBlank()) {
            problems.add("title is required");
        }
        if (record.getPublishedYear() == null || record.getPublishedYear() < 1450 || record.getPublishedYear() > 2100) {
            problems.add("publishedYear must be 1450-2100");
        }
        if (record.getTotalCopies() == null || record.getTotalCopies() < 0) {
            problems.add("totalCopies must be zero or positive");
        } else if (existing != null && record.getTotalCopies() < existing.getActiveLoans()) {
            problems.add("totalCopies below copies on loan (" + existing.getActiveLoans() + ")");
        }
        if (record.getAuthors().isEmpty() || record.getAuthors().stream().anyMatch(a -> a == null || a.isBlank())) {
            problems.add("at least one author name is required");
        }
        return problems;
    }
}
