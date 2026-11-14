package course.ch06.notify;

import course.ch06.domain.Notifier;

import java.util.List;

/**
 * Рассылка по всем каналам сразу.
 *
 * УРОК 3, ШАГ 3. Теория и задания: chapters/06-spring-core/theory/03-many-implementations.md
 * Проверка шага: ./gradlew :ch06-spring-core:test --tests "*ManyImplementationsTest.step03*"
 */
public class BroadcastService {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Конструктор — получить все способы отправки.
    // ════════════════════════════════════════════════════════════════
    public BroadcastService(List<Notifier> notifiers) {
        // твой код здесь ↓
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. broadcast — отправить сообщение всеми способами.
    // ════════════════════════════════════════════════════════════════
    public int broadcast(String member, String message) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }
}
