package course.ch05;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * УРОК 4. JDBC: запросы из Java.
 *
 * Теория и задания: chapters/05-sql-jdbc/theory/04-jdbc.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*JdbcBasicsTest.step01*"
 *
 * Соединение с базой каждый метод получает параметром. Закрывать его не нужно: это сделает тот, кто его открыл.
 */
public class JdbcBasics {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. countBooks — сколько книг в каталоге.
    // ════════════════════════════════════════════════════════════════
    public static int countBooks(Connection connection) throws SQLException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. titlesByGenre — названия книг жанра.
    // ════════════════════════════════════════════════════════════════
    public static List<String> titlesByGenre(Connection connection, String genre) throws SQLException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. findBookById — книга по идентификатору.
    // ════════════════════════════════════════════════════════════════
    public static Optional<Book> findBookById(Connection connection, long id) throws SQLException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. searchMembers — ИСПРАВЬ БАГ: поиск читателей по части имени небезопасен.
    // ════════════════════════════════════════════════════════════════
    public static List<String> searchMembers(Connection connection, String namePart) throws SQLException {
        String sql = "SELECT name FROM members WHERE name ILIKE '%" + namePart + "%' ORDER BY name";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            List<String> names = new ArrayList<>();
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
            return names;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. insertAuthor — добавить автора и вернуть его идентификатор.
    // ════════════════════════════════════════════════════════════════
    public static long insertAuthor(Connection connection, String name, String country) throws SQLException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. updatePrice — изменить цену книги.
    // ════════════════════════════════════════════════════════════════
    public static boolean updatePrice(Connection connection, long bookId, long newPriceCents) throws SQLException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
