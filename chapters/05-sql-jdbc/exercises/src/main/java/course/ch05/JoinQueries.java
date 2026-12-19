package course.ch05;

/**
 * УРОК 2. Соединение таблиц и группировка.
 *
 * Теория и задания: chapters/05-sql-jdbc/theory/02-join-group.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*JoinQueriesTest.step01*"
 *
 * Каждый метод возвращает текст SQL-запроса. Тест выполняет его в базе и сравнивает результат.
 */
public class JoinQueries {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. booksWithAuthors — книги с именами авторов.
    // ════════════════════════════════════════════════════════════════
    public static String booksWithAuthors() {
        return """
                SELECT b.title, a.name FROM books b
                JOIN authors a ON a.id = b.author_id
                ORDER BY b.title
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. authorsWithBookCount — авторы и число их книг.
    // ════════════════════════════════════════════════════════════════
    public static String authorsWithBookCount() {
        return """
                SELECT a.name, COUNT(b.author_id)
                     FROM authors a
                     LEFT JOIN books b ON b.author_id = a.id
                     GROUP BY a.name
                     ORDER BY count DESC, a.name
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. activeLoans — кто какую книгу держит на руках.
    // ════════════════════════════════════════════════════════════════
    public static String activeLoans() {
        return """
                SELECT m.name, b.title, l.borrowed_on
                     FROM loans l
                	 LEFT JOIN members m ON l.member_id = m.id
                     LEFT JOIN books b ON l.book_id = b.id
                	 WHERE l.returned_on IS NULL
                	 ORDER BY l.borrowed_on
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. genreStats — сводка по жанрам.
    // ════════════════════════════════════════════════════════════════
    public static String genreStats() {
        return """
                SELECT b.genre, COUNT(*), MIN(b.price_cents), MAX(b.price_cents)
                FROM ch05.books b
                GROUP BY b.genre
                ORDER BY b.genre
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. popularBooks — книги, которые брали не меньше двух раз.
    // ════════════════════════════════════════════════════════════════
    public static String popularBooks() {
        return """
                SELECT b.title, COUNT(*)
                 FROM ch05.loans l
                 JOIN ch05.books b ON b.id = l.book_id
                 GROUP BY l.book_id, b.title
                 HAVING COUNT(*) > 1
                ORDER BY count DESC , b.title
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. neverBorrowed — книги, которые не брали ни разу.
    // ════════════════════════════════════════════════════════════════
    public static String neverBorrowed() {
        return """
                SELECT b.title FROM ch05.books b
                                                                                                              WHERE NOT EXISTS (SELECT 1 FROM ch05.loans l WHERE l.book_id = b.id)
                                                                                              			   ORDER BY b.title
                """;
    }
}
