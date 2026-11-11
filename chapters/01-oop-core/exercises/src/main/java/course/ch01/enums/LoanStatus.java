package course.ch01.enums;

/**
 * Урок 4. Статус выдачи книги.
 *
 * <pre>
 *            ┌──────────► RETURNED
 *   ACTIVE ──┼──► OVERDUE ──┬──► RETURNED
 *            │              └──► LOST
 *            └──────────► LOST
 * </pre>
 */
public enum LoanStatus {
    ACTIVE,
    OVERDUE,
    RETURNED,
    LOST;

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. isFinal — финальный ли это статус.
    // ════════════════════════════════════════════════════════════════
    public boolean isFinal() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. canTransitionTo — разрешён ли переход в другой статус.
    // ════════════════════════════════════════════════════════════════
    public boolean canTransitionTo(LoanStatus next) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
