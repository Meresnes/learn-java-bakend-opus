package course.ch06.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Готовый код. Отправитель, который ничего никуда не отправляет, а запоминает сообщения.
 * От него наследуются учебные EmailNotifier, SmsNotifier и другие: так тесты видят,
 * какой именно отправитель получил сообщение.
 */
public class RecordingNotifier implements Notifier {

    private final String channel;
    private final List<String> sent = new ArrayList<>();

    public RecordingNotifier(String channel) {
        this.channel = channel;
    }

    @Override
    public void send(String recipient, String message) {
        sent.add(recipient + ": " + message);
    }

    /** Канал отправки: "email", "sms"... */
    public String channel() {
        return channel;
    }

    /** Отправленные сообщения в виде "получатель: текст". */
    public List<String> sent() {
        return List.copyOf(sent);
    }
}
