package course.ch01.inheritance;

import java.util.Objects;

public class CappedFee implements FeePolicy {

    private final FeePolicy inner;
    private final long capCents;

    public CappedFee(FeePolicy inner, long capCents) {
        this.inner = Objects.requireNonNull(inner, "inner");
        if (capCents < 0) {
            throw new IllegalArgumentException("capCents must be >= 0");
        }
        this.capCents = capCents;
    }

    @Override
    public long feeCents(long overdueDays) {
        return Math.min(inner.feeCents(overdueDays), capCents);
    }
}
