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
       long res = 0;

       for (Map.Entry<LibraryItem,LocalDate> entry: loans.entrySet()) {
           if (  entry.getKey().isOverdue(entry.getValue(), today)) {
               res += policy.feeCents(entry.getKey().overdueDays(entry.getValue(), today));
           }
       }

       return res;
    }
}
