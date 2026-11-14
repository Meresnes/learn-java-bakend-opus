package course.ch06.manual;

import course.ch06.domain.Notifier;

/**
 * УРОК 1, ШАГ 3. Точка сборки приложения.
 *
 * Теория и задания: chapters/06-spring-core/theory/01-dependency-injection.md
 * Проверка шага:    ./gradlew :ch06-spring-core:test --tests "*ManualDiTest.step03*"
 */
public final class LibraryFactory {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. borrowService — собрать готовый сервис выдачи.
    // ════════════════════════════════════════════════════════════════
    public static BorrowService borrowService(Notifier notifier) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    private LibraryFactory() {
    }
}
