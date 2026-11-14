package course.ch06;

import course.ch06.domain.Book;
import course.ch06.domain.InMemoryBookRepository;
import course.ch06.domain.RecordingNotifier;
import course.ch06.domain.SampleData;
import course.ch06.manual.BorrowService;
import course.ch06.manual.DueDateCalculator;
import course.ch06.manual.LibraryFactory;
import course.ch06.manual.ReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;

import static course.ch06.domain.SampleData.CLEAN_CODE;
import static course.ch06.domain.SampleData.DUNE;
import static course.ch06.domain.SampleData.SAPIENS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
class ManualDiTest {

    /** Часы, которые всегда показывают 1 марта 2026 года. */
    private static final Clock MARCH_1 = Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);

    @Test
    @DisplayName("Шаг 1 · borrow уменьшает число экземпляров и отправляет сообщение")
    void step01_borrow() {
        InMemoryBookRepository books = new InMemoryBookRepository(SampleData.books());
        RecordingNotifier notifier = new RecordingNotifier("test");
        BorrowService service = new BorrowService(books, notifier);

        service.borrow(CLEAN_CODE, "ann");

        assertThat(books.findByIsbn(CLEAN_CODE)).contains(new Book(CLEAN_CODE, "Clean Code", 1));
        assertThat(notifier.sent()).containsExactly("ann: You borrowed Clean Code");
    }

    @Test
    @DisplayName("Шаг 1 · borrow: книги нет или все экземпляры выданы")
    void step01_borrowErrors() {
        InMemoryBookRepository books = new InMemoryBookRepository(SampleData.books());
        RecordingNotifier notifier = new RecordingNotifier("test");
        BorrowService service = new BorrowService(books, notifier);

        assertThatThrownBy(() -> service.borrow("0000000000000", "ann")).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> service.borrow(SAPIENS, "ann")).isInstanceOf(IllegalStateException.class);
        service.borrow(DUNE, "ann");
        assertThatThrownBy(() -> service.borrow(DUNE, "bob"))
                .as("единственный экземпляр Dune уже выдан").isInstanceOf(IllegalStateException.class);
        assertThat(notifier.sent()).as("сообщение только об успешной выдаче").hasSize(1);
    }

    @Test
    @DisplayName("Шаг 2 · DueDateCalculator берёт «сегодня» из переданных часов")
    void step02_dueDate() {
        DueDateCalculator calculator = new DueDateCalculator(MARCH_1, 14);
        assertThat(calculator.dueDate()).isEqualTo(LocalDate.of(2026, 3, 15));
        assertThat(new DueDateCalculator(MARCH_1, 30).dueDate()).isEqualTo(LocalDate.of(2026, 3, 31));
        assertThat(calculator.isOverdue(LocalDate.of(2026, 2, 28))).isTrue();
        assertThat(calculator.isOverdue(LocalDate.of(2026, 3, 1))).as("последний день — ещё не просрочка").isFalse();
    }

    @Test
    @DisplayName("Шаг 3 · LibraryFactory собирает рабочий сервис с исходным каталогом")
    void step03_factory() {
        RecordingNotifier notifier = new RecordingNotifier("test");
        BorrowService service = LibraryFactory.borrowService(notifier);
        service.borrow(DUNE, "ann");
        assertThatThrownBy(() -> service.borrow(DUNE, "bob"))
                .as("в исходном каталоге у Dune один экземпляр").isInstanceOf(IllegalStateException.class);
        assertThat(notifier.sent()).containsExactly("ann: You borrowed Dune");

        BorrowService another = LibraryFactory.borrowService(new RecordingNotifier("test"));
        another.borrow(DUNE, "kate");   // не должно упасть: у нового сервиса своё хранилище
    }

    @Test
    @DisplayName("Шаг 4 · ReportService работает с переданным хранилищем (исправить)")
    void step04_report() {
        ReportService report = new ReportService(new InMemoryBookRepository(List.of(
                new Book("1111111111111", "Zebra", 1),
                new Book("2222222222222", "Apple", 3),
                new Book("3333333333333", "Ghost", 0))));
        assertThat(report.availableTitles())
                .as("отчёт должен строиться по хранилищу, которое передали в конструктор")
                .containsExactly("Apple", "Zebra");
    }
}
