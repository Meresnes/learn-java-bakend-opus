package course.mdm;

import javax.servlet.*;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Один комплект ресурсов на время жизни приложения. */
public class App implements ServletContextListener {
    static Platform platform;
    private LocalBus bus;

    private String config(String key) {
        return System.getProperty("mdm." + key, System.getenv(key));
    }

    @Override public void contextInitialized(ServletContextEvent event) {
        try {
            Class.forName("org.postgresql.Driver");
            var source = new DriverManagerDataSource(config("DB_URL"), config("DB_USER"), config("DB_PASSWORD"));
            var rt = new BatchRuntime(source);
            rt.db.execute("create table if not exists product (code text primary key, name text not null,"
                    + " stock int not null check(stock>=0))");
            rt.db.execute("create table if not exists outbox (id bigserial primary key, code text not null,"
                    + " sent boolean not null default false)");
            var http = new SearchHttp(config("SEARCH_URL"));
            if (!http.call("GET", "_cat/indices?format=json&h=index", null).findValuesAsText("index").contains("catalog")) {
                var fields = java.util.Map.of("code", java.util.Map.of("type","keyword"),
                        "name", java.util.Map.of("type","text"), "stock", java.util.Map.of("type","integer"));
                http.call("PUT", "catalog", java.util.Map.of("mappings", java.util.Map.of("properties", fields)));
            }
            bus = new LocalBus();
            platform = new Platform(rt, http, bus);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Override public void contextDestroyed(ServletContextEvent event) {
        try {
            if (bus != null) bus.close();
        } catch (Exception e) {
            event.getServletContext().log("Ошибка закрытия ресурсов", e);
        } finally {
            platform = null;
        }
    }
}
