package course.ch06.notify;

import course.ch06.domain.Notifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/** ЭТАЛОН к уроку 3, шаг 2. Срочные оповещения уходят по SMS. */
@Service
public class AlertService {

    private final Notifier notifier;

    public AlertService(@Qualifier("smsNotifier") Notifier notifier) {
        this.notifier = notifier;
    }

    public void alert(String member, String message) {
        notifier.send(member, "URGENT: " + message);
    }
}
