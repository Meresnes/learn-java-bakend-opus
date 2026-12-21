package course.ch16;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public final class Sql {
    private static final Properties QUERIES = new Properties();

    static {
        try (InputStream input = Sql.class.getResourceAsStream("/db/products-sql.xml")) {
            if (input == null) throw new IllegalStateException("Нет products-sql.xml");
            QUERIES.loadFromXML(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String get(String key) {
        String sql = QUERIES.getProperty(key);
        if (sql == null) throw new IllegalArgumentException(key);
        return sql;
    }

    private Sql() {}
}
