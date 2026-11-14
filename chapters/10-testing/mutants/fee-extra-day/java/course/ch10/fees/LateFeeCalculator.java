package course.ch10.fees;

/**
 * Готовый код урока 1. Штраф за просроченную книгу. Тесты к нему пишешь ты.
 *
 * Правила:
 * <ul>
 *   <li>первые {@value #GRACE_DAYS} дня просрочки бесплатны;</li>
 *   <li>за каждый следующий день — {@value #PER_DAY_CENTS} копеек;</li>
 *   <li>штраф не больше {@value #MAX_FEE_CENTS} копеек;</li>
 *   <li>читатель с премиум-абонементом платит половину итогового штрафа (уже ограниченного сверху);</li>
 *   <li>отрицательная просрочка — ошибка вызывающего кода: {@link IllegalArgumentException},
 *       в сообщении есть переданное значение.</li>
 * </ul>
 */
public final class LateFeeCalculator {

    public static final int GRACE_DAYS = 3;
    public static final long PER_DAY_CENTS = 1_000;
    public static final long MAX_FEE_CENTS = 50_000;

    /**
     * @param daysLate на сколько дней просрочена книга (0 — сдана вовремя)
     * @param premium  есть ли у читателя премиум-абонемент
     * @return штраф в копейках
     */
    public long fee(int daysLate, boolean premium) {
        if (daysLate < 0) {
            throw new IllegalArgumentException("daysLate must not be negative: " + daysLate);
        }
        if (daysLate <= GRACE_DAYS) {
            return 0;
        }
        long fee = Math.min((daysLate - GRACE_DAYS + 1) * PER_DAY_CENTS, MAX_FEE_CENTS);
        return premium ? fee / 2 : fee;
    }
}
