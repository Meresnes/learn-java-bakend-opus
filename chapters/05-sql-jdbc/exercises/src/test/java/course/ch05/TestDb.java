package course.ch05;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Помощник тестов главы 05: выполняет SQL и возвращает результат в удобном виде. Этот файл менять не нужно. */
final class TestDb {

    /** Возвращает базу в исходное состояние. */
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
            throw new AssertionError("Запрос не выполнился: " + e.getMessage().lines().findFirst().orElse("")
                    + "\nТекст запроса:\n" + sql, e);
        }
    }

    /** Выполняет команду изменения данных или структуры. Возвращает число затронутых строк. */
    static int execute(String sql) {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new AssertionError("Команда не выполнилась: " + e.getMessage().lines().findFirst().orElse("")
                    + "\nТекст команды:\n" + sql, e);
        }
    }

    /** true, если база отвергла команду (например, из-за нарушения ограничения). */
    static boolean isRejected(String sql) {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
            return false;
        } catch (SQLException e) {
            return true;
        }
    }

    /** Первое значение первой строки результата. */
    static String single(String sql) {
        List<String> rows = rows(sql);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private TestDb() {
    }
}
