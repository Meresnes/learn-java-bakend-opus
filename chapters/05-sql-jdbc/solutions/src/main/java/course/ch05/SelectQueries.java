package course.ch05;

/** ЭТАЛОН к уроку 1. */
public class SelectQueries {

    // ШАГ 1
    public static String allBookTitles() {
        return """
                SELECT title
                FROM books
                ORDER BY title
                """;
    }

    // ШАГ 2
    public static String cheapBooks() {
        return """
                SELECT title, price_cents
                FROM books
                WHERE price_cents < 3000
                ORDER BY price_cents, title
                """;
    }

    // ШАГ 3
    public static String recentProgrammingBooks() {
        return """
                SELECT title, year
                FROM books
                WHERE genre = 'PROGRAMMING' AND year > 2010
                ORDER BY year
                """;
    }

    // ШАГ 4
    public static String booksAboutDune() {
        return """
                SELECT title
                FROM books
                WHERE title ILIKE '%dune%'
                ORDER BY title
                """;
    }

    // ШАГ 5
    public static String membersWithoutCity() {
        return """
                SELECT name
                FROM members
                WHERE city IS NULL
                ORDER BY name
                """;
    }

    // ШАГ 6
    public static String threeMostExpensive() {
        return """
                SELECT title, price_cents
                FROM books
                ORDER BY price_cents DESC
                LIMIT 3
                """;
    }
}
