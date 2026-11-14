package course.ch06.lifecycle;

import course.ch06.domain.RecordingNotifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** ЭТАЛОН к уроку 4, шаг 1. Для боевой среды: настоящая отправка e-mail через SMTP-сервер. */
@Component
@Profile("prod")
public class SmtpNotifier extends RecordingNotifier {

    public SmtpNotifier() {
        super("smtp");
    }
}
