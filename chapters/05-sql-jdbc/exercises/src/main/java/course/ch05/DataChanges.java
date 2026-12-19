package course.ch05;

import java.util.List;

/**
 * УРОК 3. Изменение данных и структуры.
 *
 * Теория и задания: chapters/05-sql-jdbc/theory/03-changes.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*DataChangesTest.step01*"
 *
 * Каждый метод возвращает текст SQL-команды. Тест выполняет её и проверяет состояние базы.
 */
public class DataChanges {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. addMember — добавить читателя.
    // ════════════════════════════════════════════════════════════════
    public static String addMember() {
        return """
                INSERT INTO members (name, email, city)
                VALUES ('Eve', 'eve@mail.com', 'Sochi')
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. raiseProgrammingPrices — поднять цены на книги по программированию.
    // ════════════════════════════════════════════════════════════════
    public static String raiseProgrammingPrices() {
        return """
                UPDATE books 
                SET price_cents = price_cents + price_cents * 10 / 100
                WHERE genre = 'PROGRAMMING'
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. returnBooksOfBob — отметить возврат книг читателя.
    // ════════════════════════════════════════════════════════════════
    public static String returnBooksOfBob() {
        return """
                UPDATE loans
                SET returned_on = DATE '2026-03-01'
                WHERE member_id = 2 AND returned_on IS NULL
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. deleteOldLoans — удалить старые выдачи.
    // ════════════════════════════════════════════════════════════════
    public static String deleteOldLoans() {
        return """
                DELETE FROM loans 
                WHERE returned_on IS NOT NULL AND returned_on < DATE '2026-02-01'
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. createReviewsTable — создать таблицу отзывов.
    // ════════════════════════════════════════════════════════════════
    public static String createReviewsTable() {
        return """
                CREATE TABLE reviews (
                    id        BIGSERIAL PRIMARY KEY,
                    book_id   BIGINT NOT NULL REFERENCES books (id),
                    member_id BIGINT NOT NULL REFERENCES members (id), 
                    rating    INT NOT NULL CHECK (0 < rating AND rating < 6), 
                    comment   TEXT,
                    UNIQUE (book_id, member_id)
                )
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. deleteFrankHerbert — удалить автора вместе с его книгами.
    //   Метод возвращает несколько команд: они выполняются по порядку.
    // ════════════════════════════════════════════════════════════════
    public static List<String> deleteFrankHerbert() {
        return List.of(
                "-- первая команда",
                "-- вторая команда");
    }
}
