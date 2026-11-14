package course.ch12;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Готовый код. Главный класс приложения главы 12. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class Ch12Application {

    public static void main(String[] args) {
        SpringApplication.run(Ch12Application.class, args);
    }
}
