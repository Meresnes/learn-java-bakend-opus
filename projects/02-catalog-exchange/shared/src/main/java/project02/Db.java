package project02;

import org.postgresql.ds.PGSimpleDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Готовый код. Подключение к учебной базе (контейнер из docker-compose.yml), схема p02.
 * Если адрес базы у тебя другой, задай переменную окружения COURSE_P02_DB_URL.
 */
public final class Db {

    public static final String URL = System.getenv().getOrDefault(
            "COURSE_P02_DB_URL", "jdbc:postgresql://localhost:5432/course?currentSchema=p02");
    public static final String USER = "course";
    public static final String PASSWORD = "course";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static DataSource dataSource() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(URL);
        dataSource.setUser(USER);
        dataSource.setPassword(PASSWORD);
        return dataSource;
    }

    private Db() {
    }
}
