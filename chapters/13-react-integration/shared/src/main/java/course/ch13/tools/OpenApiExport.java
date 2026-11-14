package course.ch13.tools;

import course.ch13.Ch13Application;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Готовый код. Запускает приложение на свободном порту, скачивает /v3/api-docs и сохраняет в файл.
 * Запуск: ./gradlew :ch13-react-integration:exportOpenApi
 */
public final class OpenApiExport {

    public static void main(String[] args) throws Exception {
        Path target = Path.of(args.length > 0 ? args[0] : "openapi.json");
        SpringApplication app = new SpringApplication(Ch13Application.class);
        app.setDefaultProperties(java.util.Map.of("server.port", "0"));
        try (ConfigurableApplicationContext context = app.run()) {
            int port = ((WebServerApplicationContext) context).getWebServer().getPort();
            HttpResponse<String> response = HttpClient.newHttpClient().send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v3/api-docs")).build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                throw new IllegalStateException("/v3/api-docs answered " + response.statusCode());
            }
            Files.createDirectories(target.toAbsolutePath().getParent());
            Files.writeString(target, response.body(), StandardCharsets.UTF_8);
            System.out.println("OpenAPI saved to " + target.toAbsolutePath());
        }
    }

    private OpenApiExport() {
    }
}
