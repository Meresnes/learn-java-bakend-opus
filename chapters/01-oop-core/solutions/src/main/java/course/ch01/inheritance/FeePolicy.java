package course.ch01.inheritance;

import java.util.List;

public interface FeePolicy {

    long feeCents(long overdueDays);

    default long totalFeeCents(List<Long> overdueDaysList) {
        long total = 0;
        for (long days : overdueDaysList) {
            total += feeCents(days);
        }
        return total;
    }

    static FeePolicy noFee() {
        return overdueDays -> 0;
    }
}
