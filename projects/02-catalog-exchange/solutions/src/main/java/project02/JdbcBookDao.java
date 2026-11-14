package project02;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** ЭТАЛОН, этап 3. */
public class JdbcBookDao implements BookDao {

    private static final String SELECT = "SELECT id, isbn, title, publisher_id, year, price_cents FROM books ";

    private final DataSource dataSource;

    public JdbcBookDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE isbn = ?")) {
            statement.setString(1, isbn);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(toBook(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot find book " + isbn, e);
        }
    }

    @Override
    public List<Book> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY title");
             ResultSet rs = statement.executeQuery()) {
            return toList(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Cannot load books", e);
        }
    }

    @Override
    public List<Book> findByPublisher(long publisherId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE publisher_id = ? ORDER BY title")) {
            statement.setLong(1, publisherId);
            try (ResultSet rs = statement.executeQuery()) {
                return toList(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot load books of publisher " + publisherId, e);
        }
    }

    @Override
    public Book save(Book book) {
        String sql = "INSERT INTO books (isbn, title, publisher_id, year, price_cents) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, book.isbn());
            statement.setString(2, book.title());
            statement.setLong(3, book.publisherId());
            statement.setInt(4, book.year());
            statement.setLong(5, book.priceCents());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Book(keys.getLong(1), book.isbn(), book.title(), book.publisherId(), book.year(), book.priceCents());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot save book " + book.isbn(), e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE books SET isbn = ?, title = ?, publisher_id = ?, year = ?, price_cents = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.isbn());
            statement.setString(2, book.title());
            statement.setLong(3, book.publisherId());
            statement.setInt(4, book.year());
            statement.setLong(5, book.priceCents());
            statement.setLong(6, book.id());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot update book " + book.id(), e);
        }
    }

    @Override
    public boolean deleteByIsbn(String isbn) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM books WHERE isbn = ?")) {
            statement.setString(1, isbn);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot delete book " + isbn, e);
        }
    }

    private static List<Book> toList(ResultSet rs) throws SQLException {
        List<Book> result = new ArrayList<>();
        while (rs.next()) {
            result.add(toBook(rs));
        }
        return result;
    }

    private static Book toBook(ResultSet rs) throws SQLException {
        return new Book(rs.getLong("id"), rs.getString("isbn"), rs.getString("title"),
                rs.getLong("publisher_id"), rs.getInt("year"), rs.getLong("price_cents"));
    }
}
