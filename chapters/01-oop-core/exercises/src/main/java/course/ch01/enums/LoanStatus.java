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
        return this == RETURNED || this == LOST;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. canTransitionTo — разрешён ли переход в другой статус.
    // ════════════════════════════════════════════════════════════════
    public boolean canTransitionTo(LoanStatus next) {
       return switch (this) {
           case ACTIVE -> next == OVERDUE || next == RETURNED || next == LOST;
           case OVERDUE -> next == RETURNED || next == LOST;
           case RETURNED -> false;
           case LOST -> false;
       };
    }
}
