package course.ch01.inheritance;

import java.time.LocalDate;
import java.util.Map;

// ════════════════════════════════════════════════════════════════
// ШАГ 6 ★. FeeCalculator — суммарный штраф по всем выдачам.
// ════════════════════════════════════════════════════════════════
public class FeeCalculator {

    private final FeePolicy policy;

    public FeeCalculator(FeePolicy policy) {
        this.policy = policy;
    }

    public long totalFee(Map<LibraryItem, LocalDate> loans, LocalDate today) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
