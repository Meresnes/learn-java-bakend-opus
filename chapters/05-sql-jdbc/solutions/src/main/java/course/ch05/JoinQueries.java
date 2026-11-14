package course.ch05;

/** ЭТАЛОН к уроку 2. */
public class JoinQueries {

    // ШАГ 1
    public static String booksWithAuthors() {
        return """
                SELECT b.title, a.name
                FROM books b
                JOIN authors a ON a.id = b.author_id
                ORDER BY b.title
                """;
    }

    // ШАГ 2
    public static String authorsWithBookCount() {
        return """
                SELECT a.name, COUNT(b.id) AS books_count
                FROM authors a
                LEFT JOIN books b ON b.author_id = a.id
                GROUP BY a.id, a.name
                ORDER BY books_count DESC, a.name
                """;
    }

    // ШАГ 3
    public static String activeLoans() {
        return """
                SELECT m.name, b.title, l.borrowed_on
                FROM loans l
                JOIN members m ON m.id = l.member_id
                JOIN books b ON b.id = l.book_id
                WHERE l.returned_on IS NULL
                ORDER BY l.borrowed_on
                """;
    }

    // ШАГ 4
    public static String genreStats() {
        return """
                SELECT genre, COUNT(*), MIN(price_cents), MAX(price_cents)
                FROM books
                GROUP BY genre
                ORDER BY genre
                """;
    }

    // ШАГ 5
    public static String popularBooks() {
        return """
                SELECT b.title, COUNT(*) AS loans_count
                FROM loans l
                JOIN books b ON b.id = l.book_id
                GROUP BY b.id, b.title
                HAVING COUNT(*) >= 2
                ORDER BY loans_count DESC, b.title
                """;
    }

    // ШАГ 6
    public static String neverBorrowed() {
        return """
                SELECT b.title
                FROM books b
                LEFT JOIN loans l ON l.book_id = b.id
                WHERE l.id IS NULL
                ORDER BY b.title
                """;
    }
}
