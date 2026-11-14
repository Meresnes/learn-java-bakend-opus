package course.ch05;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** ЭТАЛОН к уроку 5, шаги 1–5. */
public class JdbcMemberDao implements MemberDao {

    private final DataSource dataSource;

    public JdbcMemberDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ШАГ 1
    @Override
    public Optional<Member> findById(long id) {
        String sql = "SELECT id, name, email, city FROM members WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(toMember(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot find member " + id, e);
        }
    }

    // ШАГ 2
    @Override
    public List<Member> findAll() {
        String sql = "SELECT id, name, email, city FROM members ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<Member> members = new ArrayList<>();
            while (rs.next()) {
                members.add(toMember(rs));
            }
            return members;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot load members", e);
        }
    }

    // ШАГ 3
    @Override
    public Member save(Member member) {
        String sql = "INSERT INTO members (name, email, city) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, member.name());
            statement.setString(2, member.email());
            statement.setString(3, member.city());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Member(keys.getLong(1), member.name(), member.email(), member.city());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot save member " + member.email(), e);
        }
    }

    // ШАГ 4
    @Override
    public boolean update(Member member) {
        String sql = "UPDATE members SET name = ?, email = ?, city = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.name());
            statement.setString(2, member.email());
            statement.setString(3, member.city());
            statement.setLong(4, member.id());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot update member " + member.id(), e);
        }
    }

    // ШАГ 5
    @Override
    public boolean deleteById(long id) {
        String sql = "DELETE FROM members WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot delete member " + id, e);
        }
    }

    // Одно место, где строка таблицы превращается в объект.
    private static Member toMember(ResultSet rs) throws SQLException {
        return new Member(rs.getLong("id"), rs.getString("name"), rs.getString("email"), rs.getString("city"));
    }
}
