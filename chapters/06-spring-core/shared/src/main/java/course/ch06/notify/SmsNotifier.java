package course.ch06.notify;

import course.ch06.domain.RecordingNotifier;
import org.springframework.stereotype.Component;

/** Готовый код. Отправка SMS. Имя бина: smsNotifier. */
@Component
public class SmsNotifier extends RecordingNotifier {

    public SmsNotifier() {
        super("sms");
    }
}
