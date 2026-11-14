package course.ch06.spring;

import course.ch06.domain.RecordingNotifier;

/**
 * Отправка сообщений по e-mail.
 *
 * УРОК 2, ШАГ 2. Сделай класс бином. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/02-spring-container.md
 */
public class EmailNotifier extends RecordingNotifier {

    public EmailNotifier() {
        super("email");
    }
}
