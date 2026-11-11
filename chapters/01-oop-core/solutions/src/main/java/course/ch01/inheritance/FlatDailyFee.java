package course.ch01.inheritance;

public class FlatDailyFee implements FeePolicy {

    private final long perDayCents;

    public FlatDailyFee(long perDayCents) {
        if (perDayCents < 0) {
            throw new IllegalArgumentException("perDayCents must be >= 0");
        }
        this.perDayCents = perDayCents;
    }

    @Override
    public long feeCents(long overdueDays) {
        return overdueDays <= 0 ? 0 : overdueDays * perDayCents;
    }
}
