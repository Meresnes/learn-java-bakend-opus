package course.ch06.notify;

import course.ch06.domain.RecordingNotifier;
import org.springframework.stereotype.Component;

/** Готовый код. Push-уведомление в мобильное приложение. Имя бина: pushNotifier. */
@Component
public class PushNotifier extends RecordingNotifier {

    public PushNotifier() {
        super("push");
    }
}
