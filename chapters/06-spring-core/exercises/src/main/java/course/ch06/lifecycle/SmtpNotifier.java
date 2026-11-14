package course.ch06.lifecycle;

import course.ch06.domain.RecordingNotifier;
import org.springframework.stereotype.Component;

/**
 * Для боевой среды: настоящая отправка e-mail через SMTP-сервер.
 *
 * УРОК 4, ШАГ 1. Этот бин должен существовать только в боевой среде. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/04-profiles-lifecycle.md
 */
@Component
public class SmtpNotifier extends RecordingNotifier {

    public SmtpNotifier() {
        super("smtp");
    }
}
