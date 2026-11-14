package course.ch12.health;

import course.ch12.config.AppProperties;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

/** Здоровье хранилища выгрузок: папка есть и в неё можно писать (эталон). Компонент health называется storage. */
@Component
public class StorageHealthIndicator implements HealthIndicator {

    private final AppProperties properties;

    public StorageHealthIndicator(AppProperties properties) {
        this.properties = properties;
    }

    @Override
    public Health health() {
        Path dir = properties.storageDir().toAbsolutePath();
        if (Files.isDirectory(dir) && Files.isWritable(dir)) {
            return Health.up().withDetail("path", dir.toString()).build();
        }
        return Health.down()
                .withDetail("path", dir.toString())
                .withDetail("error", "not a writable directory")
                .build();
    }
}
