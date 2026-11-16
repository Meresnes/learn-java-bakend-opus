package course.ch01.inheritance;

import java.util.Objects;

// ════════════════════════════════════════════════════════════════
// ШАГ 5. CappedFee — обёртка: штраф по любой политике, но не больше лимита.
// ════════════════════════════════════════════════════════════════
public class CappedFee implements FeePolicy {
    private final FeePolicy inner;
    public final long capCents;

    public CappedFee(FeePolicy inner, long capCents) {
        this.inner = Objects.requireNonNull(inner, "inner");

        if (capCents < 0) {
            throw new IllegalArgumentException("error");
        }

        this.capCents = capCents;
    }

    @Override
    public long feeCents(long overdueDays) {
        return Math.min(inner.feeCents(overdueDays), capCents);
    }
}
