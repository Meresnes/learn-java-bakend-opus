package course.ch01.inheritance;

import java.util.List;

/**
 * Урок 2. Интерфейс — контракт «как считать штраф за просрочку».
 */
public interface FeePolicy {

    /** Штраф в копейках за указанное число дней просрочки. */
    long feeCents(long overdueDays);

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. totalFeeCents — default-метод: суммарный штраф по списку просрочек.
    // ════════════════════════════════════════════════════════════════
    default long totalFeeCents(List<Long> overdueDaysList) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    /** Готовая static-фабрика: политика «без штрафов». Лямбда реализует единственный абстрактный метод. */
    static FeePolicy noFee() {
        return overdueDays -> 0;
    }
}
