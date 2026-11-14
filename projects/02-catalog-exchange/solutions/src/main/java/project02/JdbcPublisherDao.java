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

/** ЭТАЛОН, этап 2. */
public class JdbcPublisherDao implements PublisherDao {

    private static final String COLUMNS = "id, code, name, country";

    private final DataSource dataSource;

    public JdbcPublisherDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Publisher> findById(long id) {
        return findOne("SELECT " + COLUMNS + " FROM publishers WHERE id = ?", statement -> statement.setLong(1, id));
    }

    @Override
    public Optional<Publisher> findByCode(String code) {
        return findOne("SELECT " + COLUMNS + " FROM publishers WHERE code = ?", statement -> statement.setString(1, code));
    }

    @Override
    public List<Publisher> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + COLUMNS + " FROM publishers ORDER BY code");
             ResultSet rs = statement.executeQuery()) {
            List<Publisher> result = new ArrayList<>();
            while (rs.next()) {
                result.add(toPublisher(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot load publishers", e);
        }
    }

    @Override
    public Publisher save(Publisher publisher) {
        String sql = "INSERT INTO publishers (code, name, country) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, publisher.code());
            statement.setString(2, publisher.name());
            statement.setString(3, publisher.country());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Publisher(keys.getLong(1), publisher.code(), publisher.name(), publisher.country());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot save publisher " + publisher.code(), e);
        }
    }

    @Override
    public boolean update(Publisher publisher) {
        String sql = "UPDATE publishers SET code = ?, name = ?, country = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, publisher.code());
            statement.setString(2, publisher.name());
            statement.setString(3, publisher.country());
            statement.setLong(4, publisher.id());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot update publisher " + publisher.id(), e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM publishers WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot delete publisher " + id, e);
        }
    }

    /** Подстановка параметров запроса. Свой интерфейс, потому что setXxx бросает SQLException. */
    private interface Parameters {
        void apply(PreparedStatement statement) throws SQLException;
    }

    // findById и findByCode отличаются только условием — общий код вынесен сюда.
    private Optional<Publisher> findOne(String sql, Parameters parameters) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            parameters.apply(statement);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(toPublisher(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot find publisher", e);
        }
    }

    private static Publisher toPublisher(ResultSet rs) throws SQLException {
        return new Publisher(rs.getLong("id"), rs.getString("code"), rs.getString("name"), rs.getString("country"));
    }
}
