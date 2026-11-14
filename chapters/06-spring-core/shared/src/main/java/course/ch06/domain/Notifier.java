package course.ch06.domain;

/** Готовый код. Способ отправить сообщение читателю: e-mail, SMS, push... */
public interface Notifier {

    void send(String recipient, String message);
}
