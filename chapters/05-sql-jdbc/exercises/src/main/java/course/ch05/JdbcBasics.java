package course.ch05;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * УРОК 4. JDBC: запросы из Java.
 * <p>
 * Теория и задания: chapters/05-sql-jdbc/theory/04-jdbc.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*JdbcBasicsTest.step01*"
 * <p>
 * Соединение с базой каждый метод получает параметром. Закрывать его не нужно: это сделает тот, кто его открыл.
 */
public class JdbcBasics {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. countBooks — сколько книг в каталоге.
    // ════════════════════════════════════════════════════════════════
    public static int countBooks(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM books")
        ) {
            int count = 0;
            while (resultSet.next()) {
                count += resultSet.getInt("count");
            }

            return count;
        }

    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. titlesByGenre — названия книг жанра.
    // ════════════════════════════════════════════════════════════════
    public static List<String> titlesByGenre(Connection connection, String genre) throws SQLException {
        String sql = "SELECT title FROM books WHERE genre = ? ORDER BY title";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, genre);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<String> res = new ArrayList<>();

                while (resultSet.next()) {
                    res.add(resultSet.getString("title"));
                }

                return res;
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. findBookById — книга по идентификатору.
    // ════════════════════════════════════════════════════════════════
    public static Optional<Book> findBookById(Connection connection, long id) throws SQLException {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Optional<Book> res = Optional.of(new Book(
                            resultSet.getLong("id"),
                            resultSet.getString("title"),
                            resultSet.getLong("author_id"),
                            resultSet.getString("genre"),
                            resultSet.getInt("year"),
                            resultSet.getLong("price_cents"),
                            resultSet.getInt("copies")
                    ));

                    return res;
                }
            }

        }

        return Optional.empty();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. searchMembers — ИСПРАВЬ БАГ: поиск читателей по части имени небезопасен.
    // ════════════════════════════════════════════════════════════════
    public static List<String> searchMembers(Connection connection, String namePart) throws SQLException {
        String sql = "SELECT name FROM members WHERE name ILIKE ? ORDER BY name";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + namePart + "%");
            try (ResultSet rs = statement.executeQuery()) {
                List<String> names = new ArrayList<>();
                while (rs.next()) {
                    names.add(rs.getString("name"));
                }
                return names;
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. insertAuthor — добавить автора и вернуть его идентификатор.
    // ════════════════════════════════════════════════════════════════
    public static long insertAuthor(Connection connection, String name, String country) throws SQLException {
        String sql = "INSERT INTO authors (name, country) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            statement.setString(1, name);
            statement.setString(2, country);

            int inserted = statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();

                long res = keys.getLong(inserted);

                return res;
            }

        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. updatePrice — изменить цену книги.
    // ════════════════════════════════════════════════════════════════
    public static boolean updatePrice(Connection connection, long bookId, long newPriceCents) throws SQLException {
       String sql = "UPDATE books SET price_cents = ? WHERE id = ?";

       try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
           statement.setLong(1, newPriceCents);
           statement.setLong(2, bookId);

           int updated = statement.executeUpdate();

           return updated != 0;
       }

    }
}
