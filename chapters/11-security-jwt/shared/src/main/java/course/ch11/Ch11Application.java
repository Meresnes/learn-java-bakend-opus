package course.ch11;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Готовый код. Главный класс приложения главы 11. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class Ch11Application {

    public static void main(String[] args) {
        SpringApplication.run(Ch11Application.class, args);
    }
}
