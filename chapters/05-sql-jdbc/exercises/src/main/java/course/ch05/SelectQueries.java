package course.ch05;

/**
 * УРОК 1. Запросы SELECT.
 *
 * Теория и задания: chapters/05-sql-jdbc/theory/01-select.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*SelectQueriesTest.step01*"
 *
 * Каждый метод возвращает текст SQL-запроса. Тест выполняет его в базе и сравнивает результат.
 * Запрос удобно писать текстовым блоком в тройных кавычках, как в шаге 1.
 */
public class SelectQueries {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. allBookTitles — названия всех книг.
    // ════════════════════════════════════════════════════════════════
    public static String allBookTitles() {
        return """
                SELECT title FROM books ORDER BY title;
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. cheapBooks — книги дешевле 30 рублей.
    // ════════════════════════════════════════════════════════════════
    public static String cheapBooks() {
        return """
                SELECT title, price_cents FROM books WHERE price_cents < '3000' ORDER BY price_cents, title;
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. recentProgrammingBooks — книги по программированию, изданные после 2010 года.
    // ════════════════════════════════════════════════════════════════
    public static String recentProgrammingBooks() {
        return """
                SELECT title, year FROM books WHERE year > '2010' AND genre = 'PROGRAMMING' ORDER BY year ASC
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. booksAboutDune — книги, в названии которых есть слово dune.
    // ════════════════════════════════════════════════════════════════
    public static String booksAboutDune() {
        return """
                SELECT title FROM books WHERE LOWER(title) LIKE '%dune%' ORDER BY title; 
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. membersWithoutCity — читатели, у которых не указан город.
    // ════════════════════════════════════════════════════════════════
    public static String membersWithoutCity() {
        return """
                SELECT name FROM members WHERE city IS NULL ORDER BY name
                """;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. threeMostExpensive — три самые дорогие книги.
    // ════════════════════════════════════════════════════════════════
    public static String threeMostExpensive() {
        return """
                SELECT title, price_cents FROM books ORDER BY price_cents DESC LIMIT 3
                """;
    }
}
