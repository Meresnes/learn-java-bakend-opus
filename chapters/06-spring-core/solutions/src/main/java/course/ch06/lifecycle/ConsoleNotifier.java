package course.ch06.lifecycle;

import course.ch06.domain.RecordingNotifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** ЭТАЛОН к уроку 4, шаг 1. Для разработки: сообщения просто печатаются в консоль. */
@Component
@Profile("dev")
public class ConsoleNotifier extends RecordingNotifier {

    public ConsoleNotifier() {
        super("console");
    }
}
