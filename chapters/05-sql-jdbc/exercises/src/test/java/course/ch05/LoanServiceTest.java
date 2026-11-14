package course.ch05;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 5, шаги 6–7. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 5 · транзакции")
class LoanServiceTest {

    private static final LocalDate MARCH_1 = LocalDate.of(2026, 3, 1);

    private final LoanService service = new LoanService(Db.dataSource());

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("Шаг 6 · borrowBook уменьшает число экземпляров и создаёт выдачу")
    void step06_borrowBook() {
        service.borrowBook(3, 4, MARCH_1);
        assertThat(TestDb.single("SELECT copies FROM books WHERE id = 3")).as("было 3 экземпляра").isEqualTo("2");
        assertThat(TestDb.rows("SELECT book_id, member_id, borrowed_on, returned_on FROM loans WHERE id = 9"))
                .containsExactly("3 | 4 | 2026-03-01 | null");
    }

    @Test
    @DisplayName("Шаг 6 · borrowBook: свободных экземпляров нет или книги нет — IllegalStateException")
    void step06_noCopies() {
        service.borrowBook(6, 4, MARCH_1);      // у SPQR один экземпляр, теперь их ноль
        assertThatThrownBy(() -> service.borrowBook(6, 1, MARCH_1))
                .as("последний экземпляр уже выдан")
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> service.borrowBook(999, 1, MARCH_1))
                .as("книги 999 нет")
                .isInstanceOf(IllegalStateException.class);
        assertThat(TestDb.single("SELECT copies FROM books WHERE id = 6")).as("экземпляров не может стать меньше нуля").isEqualTo("0");
        assertThat(TestDb.single("SELECT COUNT(*) FROM loans")).as("создана только одна, первая выдача").isEqualTo("9");
    }

    @Test
    @DisplayName("Шаг 7 ★ · borrowBook: если выдачу записать не удалось, число экземпляров не меняется")
    void step07_atomic() {
        assertThatThrownBy(() -> service.borrowBook(3, 999, MARCH_1))
                .as("читателя 999 нет: база не даст создать выдачу")
                .isInstanceOf(DataAccessException.class);
        assertThat(TestDb.single("SELECT copies FROM books WHERE id = 3"))
                .as("выдача не состоялась, значит экземпляр должен остаться в библиотеке: было 3")
                .isEqualTo("3");
        assertThat(TestDb.single("SELECT COUNT(*) FROM loans")).isEqualTo("8");
    }
}
