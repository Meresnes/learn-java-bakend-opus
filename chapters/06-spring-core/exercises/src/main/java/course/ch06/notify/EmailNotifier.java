package course.ch06.notify;

import course.ch06.domain.RecordingNotifier;
import org.springframework.stereotype.Component;

/**
 * Отправка e-mail.
 *
 * УРОК 3, ШАГ 1. ИСПРАВЬ: контейнер урока 3 не запускается. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/03-many-implementations.md
 */
@Component
public class EmailNotifier extends RecordingNotifier {

    public EmailNotifier() {
        super("email");
    }
}
