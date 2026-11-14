package course.ch06.manual;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;
import course.ch06.domain.InMemoryBookRepository;
import course.ch06.domain.SampleData;

import java.util.List;

/**
 * УРОК 1, ШАГ 4. Отчёт о доступных книгах.
 *
 * Теория и задания: chapters/06-spring-core/theory/01-dependency-injection.md
 * Проверка шага:    ./gradlew :ch06-spring-core:test --tests "*ManualDiTest.step04*"
 */
public class ReportService {

    private final BookRepository books;

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. ИСПРАВЬ: отчёт строится не по тому хранилищу, которое передали.
    // ════════════════════════════════════════════════════════════════
    public ReportService(BookRepository books) {
        this.books = new InMemoryBookRepository(SampleData.books());
    }

    /** Названия книг, у которых есть свободные экземпляры, по алфавиту. */
    public List<String> availableTitles() {
        return books.findAll().stream()
                .filter(book -> book.availableCopies() > 0)
                .map(Book::title)
                .sorted()
                .toList();
    }
}
