package course.ch01.enums;

import course.ch01.enums.LoanEvent.Borrowed;
import course.ch01.enums.LoanEvent.Lost;
import course.ch01.enums.LoanEvent.Returned;

import java.util.List;

public class LoanEvents {

    public static final long DAILY_FEE_CENTS = 10;
    public static final long LOST_FEE_CENTS = 500;

    public static String describe(LoanEvent event) {
        return switch (event) {
            case Borrowed(String id, var date) -> "Borrowed " + id + " on " + date;
            case Returned(String id, int days) when days > 0 -> "Returned " + id + " (overdue " + days + " days)";
            case Returned(String id, int days) -> "Returned " + id;
            case Lost(String id, long price) -> "Lost " + id;
        };
    }

    public static long fee(LoanEvent event) {
        return switch (event) {
            case Borrowed b -> 0;
            case Returned r -> r.overdueDays() * DAILY_FEE_CENTS;
            case Lost l -> l.priceCents() + LOST_FEE_CENTS;
        };
    }

    public static long totalFee(List<LoanEvent> history) {
        long total = 0;
        boolean lost = false;
        for (LoanEvent event : history) {
            if (lost) {
                throw new IllegalStateException("Event after Lost: " + event);
            }
            if (event instanceof Lost) {
                lost = true;
            }
            total += fee(event);
        }
        return total;
    }
}
