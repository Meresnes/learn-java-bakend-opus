package course.ch01.enums;

import course.ch01.enums.LoanEvent.Borrowed;
import course.ch01.enums.LoanEvent.Lost;
import course.ch01.enums.LoanEvent.Returned;

import java.time.LocalDate;
import java.util.List;

/**
 * Урок 4. Обработка sealed-иерархии {@link LoanEvent} через switch с паттернами.
 */
public class LoanEvents {

    /**
     * Штраф за день просрочки, копейки.
     */
    public static final long DAILY_FEE_CENTS = 10;
    /**
     * Административный сбор за утерю, копейки.
     */
    public static final long LOST_FEE_CENTS = 500;

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. describe — текстовое описание события.
    // ════════════════════════════════════════════════════════════════
    public static String describe(LoanEvent event) {
        return switch (event) {
            case Borrowed borrowed ->
                    "Borrowed %s on %s".formatted(borrowed.bookId(), LocalDate.of(borrowed.date().getYear(), borrowed.date().getMonth(), borrowed.date().getDayOfMonth()));
            case Lost lost -> "Lost %s".formatted(lost.bookId());
            case Returned returned when returned.overdueDays() > 0 ->
                    "Returned %s (overdue %s days)".formatted(returned.bookId(), returned.overdueDays());
            case Returned returned -> "Returned %s".formatted(returned.bookId());
        };
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. fee — сколько начислить за событие.
    // ════════════════════════════════════════════════════════════════
    public static long fee(LoanEvent event) {
        // твой код здесь ↓
        return switch (event) {
            case Borrowed ignored -> 0;
            case Returned returned -> returned.overdueDays() * DAILY_FEE_CENTS;
            case Lost lost -> lost.priceCents() + LOST_FEE_CENTS;
        };
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. totalFee — итог по истории событий одной книги.
    // ════════════════════════════════════════════════════════════════
    public static long totalFee(List<LoanEvent> history) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
