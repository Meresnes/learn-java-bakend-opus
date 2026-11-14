package course.ch06.lifecycle;

import course.ch06.domain.Notifier;
import org.springframework.stereotype.Service;

/** Готовый код. Приветствие новому читателю. */
@Service
public class WelcomeService {

    private final Notifier notifier;

    public WelcomeService(Notifier notifier) {
        this.notifier = notifier;
    }

    public void welcome(String member) {
        notifier.send(member, "Welcome to the library!");
    }
}
