package course.ch12;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Общая основа тестов главы 12. Этот файл менять не нужно.
 *
 * Один контейнер PostgreSQL на все тесты главы (Testcontainers). Нужен запущенный Docker Desktop.
 * Профиль test: ни dev, ни prod не включаются, адрес базы приходит из контейнера.
 */
@SpringBootTest(properties = "app.jwt-secret=test-secret-test-secret-test-secret-0001")
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class Ch12TestBase {

    @ServiceConnection
    protected static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    protected static final Path STORAGE;

    static {
        POSTGRES.start();
        try {
            STORAGE = Files.createTempDirectory("ch12-storage");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void storage(DynamicPropertyRegistry registry) {
        registry.add("app.storage-dir", STORAGE::toString);
    }

    @Autowired
    protected MockMvc mvc;
}
