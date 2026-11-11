package course.ch03;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** ЭТАЛОН к уроку 5. */
public class LoanReports {

    // ШАГ 1
    public static List<Loan> activeLoans(List<Loan> loans) {
        return loans.stream()
                .filter(Loan::isActive)
                .sorted(Comparator.comparing(Loan::borrowedOn))
                .toList();
    }

    // ШАГ 2
    public static List<Loan> overdue(List<Loan> loans, LocalDate today, int maxDays) {
        return activeLoans(loans).stream()
                .filter(loan -> ChronoUnit.DAYS.between(loan.borrowedOn(), today) > maxDays)
                .toList();
    }

    // ШАГ 3
    public static Map<YearMonth, Long> countByMonth(List<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> YearMonth.from(loan.borrowedOn()),
                        TreeMap::new,
                        Collectors.counting()));
    }

    // ШАГ 4
    public static double averageDurationDays(List<Loan> loans) {
        return loans.stream()
                .filter(loan -> !loan.isActive())
                .mapToLong(loan -> ChronoUnit.DAYS.between(loan.borrowedOn(), loan.returnedOn()))
                .average()
                .orElse(0.0);
    }

    // ШАГ 5
    public static Loan parseLoan(String line) {
        String[] parts = line.split(";", -1);      // -1: не отбрасывать пустое поле в конце
        if (parts.length != 4) {
            throw new IllegalArgumentException("Expected 4 fields: " + line);
        }
        try {
            LocalDate borrowedOn = LocalDate.parse(parts[2].strip());
            String returned = parts[3].strip();
            LocalDate returnedOn = returned.isEmpty() ? null : LocalDate.parse(returned);
            return new Loan(parts[0].strip(), parts[1].strip(), borrowedOn, returnedOn);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date in line: " + line, e);
        }
    }

    // ШАГ 6
    public static List<Loan> parseLoans(List<String> lines) {
        return lines.stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .map(LoanReports::parseLoan)
                .toList();
    }
}
