package course.ch01.inheritance;

// ════════════════════════════════════════════════════════════════
// ШАГ 3. FlatDailyFee — фиксированный штраф за каждый день просрочки.
// ════════════════════════════════════════════════════════════════
public class FlatDailyFee implements FeePolicy {
    private final long perDayCents;

    public FlatDailyFee(long perDayCents) {

        if (perDayCents < 0) {
            throw new IllegalArgumentException("Error");
        }

        this.perDayCents = perDayCents;
    }

    @Override
    public long feeCents(long overdueDays) {
        // твой код здесь ↓
        if (overdueDays <= 0 ) return 0;

        return overdueDays * perDayCents;
    }
}
