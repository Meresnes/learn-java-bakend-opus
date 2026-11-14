package course.ch06.notify;

import course.ch06.domain.RecordingNotifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** ЭТАЛОН к уроку 3, шаг 1. Отправка e-mail — способ по умолчанию. */
@Component
@Primary
public class EmailNotifier extends RecordingNotifier {

    public EmailNotifier() {
        super("email");
    }
}
