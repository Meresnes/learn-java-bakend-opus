package project02;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Помощник тестов мини-проекта 2. Этот файл менять не нужно. */
final class TestDb {

    /** Пересоздаёт схему по твоему schema.sql и заполняет исходными данными. */
    static void reset() {
        DbSetup.reset();
    }

    /** Выполняет запрос и возвращает строки результата: значения колонок через " | ". */
    static List<String> rows(String sql) {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            int columns = rs.getMetaData().getColumnCount();
            List<String> result = new ArrayList<>();
            while (rs.next()) {
                List<String> values = new ArrayList<>();
                for (int i = 1; i <= columns; i++) {
                    values.add(String.valueOf(rs.getObject(i)));
                }
                result.add(String.join(" | ", values));
            }
            return result;
        } catch (SQLException e) {
            throw new AssertionError("Запрос не выполнился: " + e.getMessage(), e);
        }
    }

    static String single(String sql) {
        List<String> rows = rows(sql);
        return rows.isEmpty() ? null : rows.get(0);
    }

    static void execute(String sql) {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new AssertionError("Команда не выполнилась: " + e.getMessage() + "\n" + sql, e);
        }
    }

    /** true, если база отвергла команду. */
    static boolean isRejected(String sql) {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
            return false;
        } catch (SQLException e) {
            return true;
        }
    }

    private TestDb() {
    }
}
