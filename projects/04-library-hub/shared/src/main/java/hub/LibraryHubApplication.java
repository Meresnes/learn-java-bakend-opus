package hub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Готовый код. Главный класс Library Hub. Всё остальное приложение пишешь ты. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class LibraryHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryHubApplication.class, args);
    }
}
