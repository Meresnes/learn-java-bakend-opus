package course.ch05;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 3. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 3")
class DataChangesTest {

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("Шаг 1 · в таблице появляется читатель Eve")
    void step01_addMember() {
        TestDb.execute(DataChanges.addMember());
        assertThat(TestDb.rows("SELECT name, email, city FROM members WHERE email = 'eve@mail.com'"))
                .containsExactly("Eve | eve@mail.com | Sochi");
        assertThat(TestDb.single("SELECT COUNT(*) FROM members")).as("остальные читатели на месте").isEqualTo("5");
    }

    @Test
    @DisplayName("Шаг 2 · цены книг по программированию выросли на 10%, остальные не изменились")
    void step02_raiseProgrammingPrices() {
        TestDb.execute(DataChanges.raiseProgrammingPrices());
        assertThat(TestDb.rows("SELECT title, price_cents FROM books ORDER BY id")).containsExactly(
                "Clean Code | 3850",
                "Effective Java | 4620",
                "Dune | 1500",
                "Sapiens | 2500",
                "Children of Dune | 1500",
                "SPQR | 2800",
                "Clean Architecture | 4290");
    }

    @Test
    @DisplayName("Шаг 3 · книги Bob возвращены 1 марта, чужие выдачи не тронуты")
    void step03_returnBooksOfBob() {
        TestDb.execute(DataChanges.returnBooksOfBob());
        assertThat(TestDb.rows("SELECT id, returned_on FROM loans WHERE member_id = 2 ORDER BY id"))
                .as("уже возвращённая выдача 2 сохраняет свою дату")
                .containsExactly("2 | 2026-02-02", "7 | 2026-03-01", "8 | 2026-03-01");
        assertThat(TestDb.single("SELECT COUNT(*) FROM loans WHERE returned_on IS NULL"))
                .as("книги Kate по-прежнему на руках").isEqualTo("2");
    }

    @Test
    @DisplayName("Шаг 4 · удалены выдачи, возвращённые до 1 февраля")
    void step04_deleteOldLoans() {
        TestDb.execute(DataChanges.deleteOldLoans());
        assertThat(TestDb.rows("SELECT id FROM loans ORDER BY id"))
                .as("удаляется только выдача 1; невозвращённые книги остаются")
                .containsExactly("2", "3", "4", "5", "6", "7", "8");
    }

    @Test
    @DisplayName("Шаг 5 · таблица reviews принимает правильные отзывы")
    void step05_reviewsAcceptValid() {
        TestDb.execute(DataChanges.createReviewsTable());
        TestDb.execute("INSERT INTO reviews (book_id, member_id, rating, comment) VALUES (3, 1, 5, 'Great')");
        TestDb.execute("INSERT INTO reviews (book_id, member_id, rating) VALUES (3, 2, 1)");
        assertThat(TestDb.rows("SELECT book_id, member_id, rating, comment FROM reviews ORDER BY id"))
                .as("комментарий необязателен; идентификатор отзыва база выдаёт сама")
                .containsExactly("3 | 1 | 5 | Great", "3 | 2 | 1 | null");
        assertThat(TestDb.single("SELECT COUNT(DISTINCT id) FROM reviews")).isEqualTo("2");
    }

    @Test
    @DisplayName("Шаг 5 · таблица reviews отвергает неправильные отзывы")
    void step05_reviewsRejectInvalid() {
        TestDb.execute(DataChanges.createReviewsTable());
        TestDb.execute("INSERT INTO reviews (book_id, member_id, rating) VALUES (3, 1, 5)");
        assertThat(TestDb.isRejected("INSERT INTO reviews (book_id, member_id, rating) VALUES (1, 1, 6)"))
                .as("оценка больше 5").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO reviews (book_id, member_id, rating) VALUES (1, 1, 0)"))
                .as("оценка меньше 1").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO reviews (book_id, member_id) VALUES (1, 1)"))
                .as("отзыв без оценки").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO reviews (book_id, member_id, rating) VALUES (999, 1, 5)"))
                .as("книги 999 не существует").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO reviews (book_id, member_id, rating) VALUES (1, 999, 5)"))
                .as("читателя 999 не существует").isTrue();
        assertThat(TestDb.isRejected("INSERT INTO reviews (book_id, member_id, rating) VALUES (3, 1, 4)"))
                .as("второй отзыв того же читателя на ту же книгу").isTrue();
    }

    @Test
    @DisplayName("Шаг 6 ★ · автор Frank Herbert удалён вместе с книгами и их выдачами")
    void step06_deleteFrankHerbert() {
        for (String command : DataChanges.deleteFrankHerbert()) {
            TestDb.execute(command);
        }
        assertThat(TestDb.single("SELECT COUNT(*) FROM authors WHERE name = 'Frank Herbert'")).isEqualTo("0");
        assertThat(TestDb.single("SELECT COUNT(*) FROM authors")).as("остальные авторы на месте").isEqualTo("5");
        assertThat(TestDb.rows("SELECT title FROM books ORDER BY id"))
                .containsExactly("Clean Code", "Effective Java", "Sapiens", "SPQR", "Clean Architecture");
        assertThat(TestDb.rows("SELECT id FROM loans ORDER BY id"))
                .as("выдачи чужих книг сохраняются").containsExactly("3", "4", "6", "7");
    }
}
