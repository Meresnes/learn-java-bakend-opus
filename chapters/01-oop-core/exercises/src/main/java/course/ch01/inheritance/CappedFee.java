package course.ch01.inheritance;

// ════════════════════════════════════════════════════════════════
// ШАГ 5. CappedFee — обёртка: штраф по любой политике, но не больше лимита.
// ════════════════════════════════════════════════════════════════
public class CappedFee implements FeePolicy {

    public CappedFee(FeePolicy inner, long capCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    @Override
    public long feeCents(long overdueDays) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
