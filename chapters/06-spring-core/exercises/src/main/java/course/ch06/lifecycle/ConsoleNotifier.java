package course.ch06.lifecycle;

import course.ch06.domain.RecordingNotifier;
import org.springframework.stereotype.Component;

/**
 * Для разработки: сообщения просто печатаются в консоль.
 *
 * УРОК 4, ШАГ 1. Этот бин должен существовать только при разработке. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/04-profiles-lifecycle.md
 */
@Component
public class ConsoleNotifier extends RecordingNotifier {

    public ConsoleNotifier() {
        super("console");
    }
}
