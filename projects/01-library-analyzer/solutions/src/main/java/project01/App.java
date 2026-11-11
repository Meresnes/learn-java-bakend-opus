package project01;

import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** ЭТАЛОН, этап 6. */
public class App {

    static final int DEFAULT_TOP = 5;
    static final int MAX_LOAN_DAYS = 14;

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length < 2) {
            err.println("Usage: <data-dir> <top-books [n] | genres | members [n] | overdue [date] | unread>");
            return 1;
        }
        String command = args[1];
        String option = args.length > 2 ? args[2] : null;
        try {
            // Сначала проверяем команду и её параметр, чтобы не читать файлы зря.
            switch (command) {
                case "top-books", "members" -> parseCount(option);
                case "overdue" -> parseDate(option);
                case "genres", "unread" -> { }
                default -> throw new IllegalArgumentException("Unknown command: " + command);
            }
            Reports reports = new Reports(LibraryLoader.load(Path.of(args[0])));
            String text = switch (command) {
                case "top-books" -> ReportFormatter.ranking(reports.topBooks(parseCount(option)));
                case "members" -> ReportFormatter.ranking(reports.mostActiveMembers(parseCount(option)));
                case "genres" -> ReportFormatter.genres(reports.loansByGenre());
                case "overdue" -> ReportFormatter.overdue(reports.overdue(parseDate(option), MAX_LOAN_DAYS));
                default -> ReportFormatter.titles(reports.neverBorrowed());
            };
            out.println(text);
            return 0;
        } catch (IllegalArgumentException e) {       // ошибка в аргументах команды
            err.println(e.getMessage());
            return 1;
        } catch (DataException e) {                  // ошибка в файлах с данными
            err.println("Data error: " + e.getMessage());
            return 2;
        }
    }

    private static int parseCount(String option) {
        if (option == null) {
            return DEFAULT_TOP;
        }
        try {
            int n = Integer.parseInt(option);
            if (n <= 0) {
                throw new IllegalArgumentException("Count must be positive: " + option);
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + option, e);
        }
    }

    private static LocalDate parseDate(String option) {
        if (option == null) {
            return LocalDate.now();     // единственное место, где берём «сегодня»: на границе программы
        }
        try {
            return LocalDate.parse(option);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date, expected YYYY-MM-DD: " + option, e);
        }
    }
}
