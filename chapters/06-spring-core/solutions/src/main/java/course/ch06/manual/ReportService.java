package course.ch06.manual;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;

import java.util.List;

/** ЭТАЛОН к уроку 1, шаг 4. */
public class ReportService {

    private final BookRepository books;

    public ReportService(BookRepository books) {
        // Было: this.books = new InMemoryBookRepository(SampleData.books());
        // Класс сам выбирал себе хранилище и игнорировал переданное.
        this.books = books;
    }

    public List<String> availableTitles() {
        return books.findAll().stream()
                .filter(book -> book.availableCopies() > 0)
                .map(Book::title)
                .sorted()
                .toList();
    }
}
