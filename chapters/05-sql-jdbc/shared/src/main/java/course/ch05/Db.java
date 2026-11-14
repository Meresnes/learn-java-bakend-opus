package course.ch05;

import org.postgresql.ds.PGSimpleDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Готовый код. Параметры подключения к учебной базе (контейнер из docker-compose.yml).
 *
 * <p>Параметр {@code currentSchema=ch05} в адресе означает, что запросы без указания схемы
 * работают с таблицами схемы ch05: можно писать {@code SELECT * FROM books}.
 *
 * <p>Если порт 5432 у тебя занят и ты поменял его в docker-compose.yml, задай переменную
 * окружения COURSE_DB_URL с новым адресом.
 */
public final class Db {

    public static final String URL = System.getenv().getOrDefault(
            "COURSE_DB_URL", "jdbc:postgresql://localhost:5432/course?currentSchema=ch05");
    public static final String USER = "course";
    public static final String PASSWORD = "course";

    /** Новое соединение с базой. Его нужно закрыть после использования (try-with-resources). */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Источник соединений: объект, у которого можно попросить соединение методом getConnection(). */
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
