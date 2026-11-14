package course.ch05;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** ЭТАЛОН к уроку 4. */
public class JdbcBasics {

    // ШАГ 1
    public static int countBooks(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM books")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ШАГ 2
    public static List<String> titlesByGenre(Connection connection, String genre) throws SQLException {
        String sql = "SELECT title FROM books WHERE genre = ? ORDER BY title";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, genre);
            try (ResultSet rs = statement.executeQuery()) {
                List<String> titles = new ArrayList<>();
                while (rs.next()) {
                    titles.add(rs.getString("title"));
                }
                return titles;
            }
        }
    }

    // ШАГ 3
    public static Optional<Book> findBookById(Connection connection, long id) throws SQLException {
        String sql = "SELECT id, title, author_id, genre, year, price_cents, copies FROM books WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Book(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getLong("author_id"),
                        rs.getString("genre"),
                        rs.getInt("year"),
                        rs.getLong("price_cents"),
                        rs.getInt("copies")));
            }
        }
    }

    // ШАГ 4
    public static List<String> searchMembers(Connection connection, String namePart) throws SQLException {
        // Было: "... WHERE name ILIKE '%" + namePart + "%'" — текст пользователя становился частью запроса.
        // Теперь значение передаётся параметром и никогда не выполняется как SQL.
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

    // ШАГ 5
    public static long insertAuthor(Connection connection, String name, String country) throws SQLException {
        String sql = "INSERT INTO authors (name, country) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, country);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    // ШАГ 6
    public static boolean updatePrice(Connection connection, long bookId, long newPriceCents) throws SQLException {
        String sql = "UPDATE books SET price_cents = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, newPriceCents);
            statement.setLong(2, bookId);
            return statement.executeUpdate() > 0;
        }
    }
}
