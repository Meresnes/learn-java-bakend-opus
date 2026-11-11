package project01;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** ЭТАЛОН, этап 5. */
public class ReportFormatter {

    static final String NO_DATA = "(no data)";

    public static String ranking(List<Stat> stats) {
        if (stats.isEmpty()) {
            return NO_DATA;
        }
        return IntStream.range(0, stats.size())
                .mapToObj(i -> (i + 1) + ". " + stats.get(i).name() + " - " + stats.get(i).count())
                .collect(Collectors.joining("\n"));
    }

    public static String genres(Map<Genre, Long> loansByGenre) {
        if (loansByGenre.isEmpty()) {
            return NO_DATA;
        }
        return loansByGenre.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));
    }

    public static String overdue(List<OverdueLoan> loans) {
        if (loans.isEmpty()) {
            return NO_DATA;
        }
        return loans.stream()
                .map(l -> l.memberName() + ": " + l.bookTitle() + " (" + l.daysOverdue() + " days overdue)")
                .collect(Collectors.joining("\n"));
    }

    public static String titles(List<String> titles) {
        if (titles.isEmpty()) {
            return NO_DATA;
        }
        return titles.stream()
                .map(title -> "- " + title)
                .collect(Collectors.joining("\n"));
    }
}
