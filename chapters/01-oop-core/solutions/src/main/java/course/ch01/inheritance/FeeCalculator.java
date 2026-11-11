package course.ch01.inheritance;

import java.time.LocalDate;
import java.util.Map;

public class FeeCalculator {

    private final FeePolicy policy;

    public FeeCalculator(FeePolicy policy) {
        this.policy = policy;
    }

    public long totalFee(Map<LibraryItem, LocalDate> loans, LocalDate today) {
        long total = 0;
        for (var entry : loans.entrySet()) {
            long overdue = entry.getKey().overdueDays(entry.getValue(), today);
            total += policy.feeCents(overdue);
        }
        return total;
    }
}
