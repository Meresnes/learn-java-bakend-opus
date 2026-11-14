package course.ch06;

import course.ch06.domain.Book;
import course.ch06.domain.BookRepository;
import course.ch06.spring.AppConfig;
import course.ch06.spring.BorrowService;
import course.ch06.spring.CatalogRepository;
import course.ch06.spring.DueDateCalculator;
import course.ch06.spring.EmailNotifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.Clock;
import java.time.LocalDate;

import static course.ch06.domain.SampleData.CLEAN_CODE;
import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 2. Этот файл менять не нужно. */
@DisplayName("Урок 2")
class SpringContainerTest {

    @Test
    @DisplayName("Шаг 1 · контейнер находит хранилище каталога сам")
    void step01_scan() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            BookRepository repository = context.getBean(BookRepository.class);
            assertThat(repository).as("бин нашёлся по интерфейсу").isInstanceOf(CatalogRepository.class);
            assertThat(repository.findAll()).hasSize(3);
        }
    }

    @Test
    @DisplayName("Шаг 2 · сервис выдачи собран контейнером из тех же бинов")
    void step02_wiring() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            context.getBean(BorrowService.class).borrow(CLEAN_CODE, "ann");

            assertThat(context.getBean(EmailNotifier.class).sent())
                    .as("сообщение получил бин EmailNotifier из контейнера")
                    .containsExactly("ann: You borrowed Clean Code");
            assertThat(context.getBean(CatalogRepository.class).findByIsbn(CLEAN_CODE))
                    .as("сервис изменил именно бин-хранилище из контейнера")
                    .contains(new Book(CLEAN_CODE, "Clean Code", 1));
            assertThat(context.getBean(BorrowService.class))
                    .as("по умолчанию бин один на весь контейнер")
                    .isSameAs(context.getBean(BorrowService.class));
        }
    }

    @Test
    @DisplayName("Шаг 3 · часы — бин из метода конфигурации, калькулятор срока их получает")
    void step03_beanMethod() {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            assertThat(context.getBean(Clock.class)).isNotNull();
            assertThat(context.getBean(DueDateCalculator.class).dueDate())
                    .isEqualTo(LocalDate.now(context.getBean(Clock.class)).plusDays(14));
        }
    }
}
