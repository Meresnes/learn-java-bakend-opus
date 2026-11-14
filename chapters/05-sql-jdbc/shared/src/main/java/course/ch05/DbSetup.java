package course.ch05;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Готовый код. Пересоздаёт схему ch05 и заполняет её исходными данными.
 * Скрипты лежат в shared/src/main/resources/ch05: schema.sql и data.sql.
 *
 * <p>Запуск вручную: {@code ./gradlew :ch05-sql-jdbc:resetDb}. Тесты вызывают reset() перед каждой проверкой.
 */
public final class DbSetup {

    public static void main(String[] args) {
        reset();
        System.out.println("Schema ch05 recreated with initial data.");
    }

    public static void reset() {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement()) {
            statement.execute(readResource("/ch05/schema.sql"));
            statement.execute(readResource("/ch05/data.sql"));
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось подключиться к базе или создать схему. Запущен ли PostgreSQL? "
                            + "Выполни в корне проекта: docker compose up -d. Причина: " + e.getMessage(), e);
        }
    }

    private static String readResource(String path) {
        try (InputStream in = DbSetup.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read resource: " + path, e);
        }
    }

    private DbSetup() {
    }
}
