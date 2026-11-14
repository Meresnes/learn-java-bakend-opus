package course.ch06;

import course.ch06.notify.AlertService;
import course.ch06.notify.BroadcastService;
import course.ch06.notify.EmailNotifier;
import course.ch06.notify.LoanPolicy;
import course.ch06.notify.NotifyConfig;
import course.ch06.notify.PushNotifier;
import course.ch06.notify.ReceiptService;
import course.ch06.notify.SmsNotifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 3. Этот файл менять не нужно. */
@DisplayName("Урок 3")
class ManyImplementationsTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void startContainer() {
        context = new AnnotationConfigApplicationContext(NotifyConfig.class);
    }

    @AfterEach
    void stopContainer() {
        context.close();
    }

    @Test
    @DisplayName("Шаг 1 · контейнер стартует, квитанции уходят по e-mail")
    void step01_primary() {
        context.getBean(ReceiptService.class).sendReceipt("ann", "Dune");
        assertThat(context.getBean(EmailNotifier.class).sent()).containsExactly("ann: Receipt: Dune");
        assertThat(context.getBean(SmsNotifier.class).sent()).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · срочные оповещения уходят по SMS")
    void step02_qualifier() {
        context.getBean(AlertService.class).alert("bob", "Return Dune today");
        assertThat(context.getBean(SmsNotifier.class).sent()).containsExactly("bob: URGENT: Return Dune today");
        assertThat(context.getBean(EmailNotifier.class).sent()).isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · рассылка уходит всеми способами")
    void step03_list() {
        int channels = context.getBean(BroadcastService.class).broadcast("kate", "Library closed on Monday");
        assertThat(channels).isEqualTo(3);
        assertThat(context.getBean(EmailNotifier.class).sent()).containsExactly("kate: Library closed on Monday");
        assertThat(context.getBean(SmsNotifier.class).sent()).containsExactly("kate: Library closed on Monday");
        assertThat(context.getBean(PushNotifier.class).sent()).containsExactly("kate: Library closed on Monday");
    }

    @Test
    @DisplayName("Шаг 4 · правила выдачи берутся из файла настроек")
    void step04_value() {
        LoanPolicy policy = context.getBean(LoanPolicy.class);
        assertThat(policy.libraryName()).isEqualTo("City Library");
        assertThat(policy.loanDays()).isEqualTo(21);
        assertThat(policy.maxBooks()).as("в файле не задано — значение по умолчанию").isEqualTo(3);
    }
}
