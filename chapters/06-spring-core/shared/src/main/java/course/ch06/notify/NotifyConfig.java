package course.ch06.notify;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Готовый код. Конфигурация урока 3: бины пакета course.ch06.notify
 * и настройки из файла ch06/library.properties.
 */
@Configuration
@ComponentScan("course.ch06.notify")
@PropertySource("classpath:ch06/library.properties")
public class NotifyConfig {
}
