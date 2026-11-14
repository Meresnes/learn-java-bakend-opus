package course.ch06.lifecycle;

import course.ch06.domain.BookRepository;
import course.ch06.domain.InMemoryBookRepository;
import course.ch06.domain.SampleData;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/** Готовый код. Конфигурация урока 4. */
@Configuration
@ComponentScan("course.ch06.lifecycle")
public class LifecycleConfig {

    @Bean
    public BookRepository bookRepository() {
        return new InMemoryBookRepository(SampleData.books());
    }
}
