package project02;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Готовый код. Пересоздаёт схему p02 по ТВОЕМУ файлу schema.sql (этап 1)
 * и заполняет её готовыми данными из data.sql.
 *
 * <p>Запуск вручную: {@code ./gradlew :p02-catalog-exchange:resetDb}.
 * Тесты вызывают reset() перед каждой проверкой.
 */
public final class DbSetup {

    public static void main(String[] args) {
        reset();
        System.out.println("Schema p02 recreated with initial data.");
    }

    public static void reset() {
        try (Connection connection = Db.connect();
             Statement statement = connection.createStatement()) {
            statement.execute(readResource("/p02/schema.sql"));
            try {
                statement.execute(readResource("/p02/data.sql"));
            } catch (SQLException e) {
                throw new IllegalStateException(
                        "Схема создана, но исходные данные в неё не легли. Проверь schema.sql (этап 1): "
                                + "есть ли таблицы publishers и books с нужными колонками. Причина: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось подключиться к базе или выполнить schema.sql. Запущен ли PostgreSQL? "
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
