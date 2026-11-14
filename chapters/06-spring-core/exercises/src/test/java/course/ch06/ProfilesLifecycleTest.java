package course.ch06;

import course.ch06.domain.Book;
import course.ch06.domain.Notifier;
import course.ch06.domain.RecordingNotifier;
import course.ch06.lifecycle.CatalogCache;
import course.ch06.lifecycle.LifecycleConfig;
import course.ch06.lifecycle.LoanBasket;
import course.ch06.lifecycle.WelcomeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static course.ch06.domain.SampleData.DUNE;
import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 4. Этот файл менять не нужно. */
@DisplayName("Урок 4")
class ProfilesLifecycleTest {

    /** Контейнер урока 4 с указанным активным профилем. */
    private static AnnotationConfigApplicationContext start(String profile) {
        var context = new AnnotationConfigApplicationContext();
        context.getEnvironment().setActiveProfiles(profile);
        context.register(LifecycleConfig.class);
        context.refresh();
        return context;
    }

    @Test
    @DisplayName("Шаг 1 · профиль dev — сообщения в консоль, профиль prod — через SMTP")
    void step01_profiles() {
        try (var dev = start("dev")) {
            dev.getBean(WelcomeService.class).welcome("ann");
            RecordingNotifier notifier = (RecordingNotifier) dev.getBean(Notifier.class);
            assertThat(notifier.channel()).isEqualTo("console");
            assertThat(notifier.sent()).containsExactly("ann: Welcome to the library!");
        }
        try (var prod = start("prod")) {
            prod.getBean(WelcomeService.class).welcome("bob");
            assertThat(((RecordingNotifier) prod.getBean(Notifier.class)).channel()).isEqualTo("smtp");
        }
    }

    @Test
    @DisplayName("Шаг 2 · у каждого читателя своя корзина")
    void step02_prototype() {
        try (var context = start("dev")) {
            LoanBasket annBasket = context.getBean(LoanBasket.class);
            LoanBasket bobBasket = context.getBean(LoanBasket.class);
            annBasket.add(DUNE);
            assertThat(bobBasket).as("каждый запрос бина даёт новую корзину").isNotSameAs(annBasket);
            assertThat(bobBasket.items()).as("в корзине Bob нет книги Ann").isEmpty();
        }
    }

    @Test
    @DisplayName("Шаг 3 · кэш загружается при старте и очищается при закрытии контейнера")
    void step03_lifecycle() {
        CatalogCache cache;
        try (var context = start("dev")) {
            cache = context.getBean(CatalogCache.class);
            assertThat(cache.size()).as("кэш должен заполниться сам, без явного вызова load()").isEqualTo(3);
            assertThat(cache.get(DUNE)).contains(new Book(DUNE, "Dune", 1));
            assertThat(cache.isClosed()).isFalse();
        }
        assertThat(cache.isClosed()).as("после закрытия контейнера должен сработать close()").isTrue();
        assertThat(cache.size()).isZero();
    }
}
