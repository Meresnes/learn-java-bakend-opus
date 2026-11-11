package project01;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

/** ЭТАЛОН, этап 2. */
public class LibraryLoader {

    public static Book toBook(List<String> row) {
        try {
            return new Book(row.get(0), row.get(1), row.get(2),
                    Genre.valueOf(row.get(3).toUpperCase()), Integer.parseInt(row.get(4)));
        } catch (IllegalArgumentException e) {      // и неизвестный жанр, и NumberFormatException
            throw new DataException("Invalid book: " + row, e);
        }
    }

    public static Member toMember(List<String> row) {
        return new Member(row.get(0), row.get(1), row.get(2));
    }

    public static Loan toLoan(List<String> row) {
        try {
            LocalDate borrowedOn = LocalDate.parse(row.get(2));
            LocalDate returnedOn = row.get(3).isEmpty() ? null : LocalDate.parse(row.get(3));
            return new Loan(row.get(0), row.get(1), borrowedOn, returnedOn);
        } catch (DateTimeParseException e) {
            throw new DataException("Invalid loan: " + row, e);
        }
    }

    public static Library load(Path dir) {
        return new Library(
                readAll(dir.resolve("books.csv"), 5, LibraryLoader::toBook),
                readAll(dir.resolve("members.csv"), 3, LibraryLoader::toMember),
                readAll(dir.resolve("loans.csv"), 4, LibraryLoader::toLoan));
    }

    // Один обобщённый метод вместо трёх одинаковых: файл → строки → объекты.
    private static <T> List<T> readAll(Path file, int columns, Function<List<String>, T> converter) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataException("Cannot read file: " + file.getFileName(), e);
        }
        try {
            return CsvParser.parse(lines, columns).stream().map(converter).toList();
        } catch (DataException e) {
            throw new DataException(file.getFileName() + ": " + e.getMessage(), e);
        }
    }
}
