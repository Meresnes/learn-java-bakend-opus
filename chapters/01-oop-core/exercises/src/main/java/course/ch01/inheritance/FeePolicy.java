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
        if (overdueDaysList == null || overdueDaysList.isEmpty()) {
            return 0;
        }

        long totalFee = 0;

        for (Long i : overdueDaysList) {
            if (i > 0) {
                totalFee += feeCents(i);
            }
        }

        return totalFee;
    }

    /** Готовая static-фабрика: политика «без штрафов». Лямбда реализует единственный абстрактный метод. */
    static FeePolicy noFee() {
        return overdueDays -> 0;
    }
}
