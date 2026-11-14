package course.ch06.notify;

import course.ch06.domain.Notifier;
import org.springframework.stereotype.Service;

import java.util.List;

/** ЭТАЛОН к уроку 3, шаг 3. Рассылка по всем каналам сразу. */
@Service
public class BroadcastService {

    private final List<Notifier> notifiers;

    public BroadcastService(List<Notifier> notifiers) {
        this.notifiers = List.copyOf(notifiers);
    }

    public int broadcast(String member, String message) {
        notifiers.forEach(notifier -> notifier.send(member, message));
        return notifiers.size();
    }
}
