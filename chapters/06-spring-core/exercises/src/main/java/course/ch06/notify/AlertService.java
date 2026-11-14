package course.ch06.notify;

import course.ch06.domain.Notifier;
import org.springframework.stereotype.Service;

/**
 * Срочные оповещения.
 *
 * УРОК 3, ШАГ 2. Оповещения должны уходить по SMS. Код методов менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/03-many-implementations.md
 */
@Service
public class AlertService {

    private final Notifier notifier;

    public AlertService(Notifier notifier) {
        this.notifier = notifier;
    }

    public void alert(String member, String message) {
        notifier.send(member, "URGENT: " + message);
    }
}
