package course.ch06.spring;

import course.ch06.domain.RecordingNotifier;
import org.springframework.stereotype.Component;

/**
 * Отправка сообщений по e-mail.
 */
@Component
public class EmailNotifier extends RecordingNotifier {

    public EmailNotifier() {
        super("email");
    }
}
