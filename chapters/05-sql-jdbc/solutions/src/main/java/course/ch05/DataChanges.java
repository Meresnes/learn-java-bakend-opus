package course.ch05;

import java.util.List;

/** ЭТАЛОН к уроку 3. */
public class DataChanges {

    // ШАГ 1
    public static String addMember() {
        return """
                INSERT INTO members (name, email, city)
                VALUES ('Eve', 'eve@mail.com', 'Sochi')
                """;
    }

    // ШАГ 2
    public static String raiseProgrammingPrices() {
        return """
                UPDATE books
                SET price_cents = price_cents * 110 / 100
                WHERE genre = 'PROGRAMMING'
                """;
    }

    // ШАГ 3
    public static String returnBooksOfBob() {
        return """
                UPDATE loans
                SET returned_on = DATE '2026-03-01'
                WHERE member_id = 2 AND returned_on IS NULL
                """;
    }

    // ШАГ 4
    public static String deleteOldLoans() {
        return """
                DELETE FROM loans
                WHERE returned_on < DATE '2026-02-01'
                """;
    }

    // ШАГ 5
    public static String createReviewsTable() {
        return """
                CREATE TABLE reviews (
                    id        BIGSERIAL PRIMARY KEY,
                    book_id   BIGINT NOT NULL REFERENCES books (id),
                    member_id BIGINT NOT NULL REFERENCES members (id),
                    rating    INT    NOT NULL CHECK (rating BETWEEN 1 AND 5),
                    comment   TEXT,
                    UNIQUE (book_id, member_id)
                )
                """;
    }

    // ШАГ 6
    public static List<String> deleteFrankHerbert() {
        // Порядок важен: сначала строки, которые ссылаются, потом те, на которые ссылаются.
        return List.of(
                "DELETE FROM loans WHERE book_id IN (SELECT id FROM books WHERE author_id = 3)",
                "DELETE FROM books WHERE author_id = 3",
                "DELETE FROM authors WHERE id = 3");
    }
}
