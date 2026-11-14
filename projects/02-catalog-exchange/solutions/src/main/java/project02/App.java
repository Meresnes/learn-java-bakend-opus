package project02;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** ЭТАЛОН, этап 6. */
public class App {

    static final String USAGE = "Usage: books | export <file> | import <file> | delete-book <isbn>";

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 0) {
            err.println(USAGE);
            return 1;
        }
        String command = args[0];
        boolean needsArgument = !command.equals("books");
        if (!List.of("books", "export", "import", "delete-book").contains(command)) {
            err.println("Unknown command: " + command + "\n" + USAGE);
            return 1;
        }
        if (needsArgument && args.length < 2) {
            err.println("Command " + command + " needs an argument\n" + USAGE);
            return 1;
        }

        DataSource dataSource = Db.dataSource();
        PublisherDao publisherDao = new JdbcPublisherDao(dataSource);
        BookDao bookDao = new JdbcBookDao(dataSource);
        try {
            return switch (command) {
                case "books" -> listBooks(publisherDao, bookDao, out);
                case "export" -> export(publisherDao, bookDao, Path.of(args[1]), out);
                case "import" -> importFile(publisherDao, bookDao, Path.of(args[1]), out);
                default -> deleteBook(bookDao, args[1], out, err);
            };
        } catch (DataAccessException | DataFormatException e) {
            err.println("Data error: " + e.getMessage());
            return 2;
        }
    }

    private static int listBooks(PublisherDao publisherDao, BookDao bookDao, PrintStream out) {
        Map<Long, String> codeById = publisherDao.findAll().stream()
                .collect(Collectors.toMap(Publisher::id, Publisher::code));
        for (Book book : bookDao.findAll()) {
            out.println(String.join(" | ", book.isbn(), book.title(), codeById.get(book.publisherId()),
                    String.valueOf(book.year()), BigDecimal.valueOf(book.priceCents(), 2).toPlainString()));
        }
        return 0;
    }

    private static int export(PublisherDao publisherDao, BookDao bookDao, Path file, PrintStream out) {
        String xml = new CatalogExporter(publisherDao, bookDao).export(LocalDate.now());
        try {
            Files.writeString(file, xml, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataFormatException("Cannot write file " + file, e);
        }
        out.println("Exported " + publisherDao.findAll().size() + " publishers and "
                + bookDao.findAll().size() + " books to " + file);
        return 0;
    }

    private static int importFile(PublisherDao publisherDao, BookDao bookDao, Path file, PrintStream out) {
        String xml;
        try {
            xml = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataFormatException("Cannot read file " + file, e);
        }
        ImportReport report = new CatalogImporter(publisherDao, bookDao).importXml(xml);
        out.println("Publishers: " + report.publishersCreated() + " created, " + report.publishersUpdated() + " updated");
        out.println("Books: " + report.booksCreated() + " created, " + report.booksUpdated() + " updated");
        out.println("Errors: " + report.errors().size());
        report.errors().forEach(error -> out.println("- " + error));
        return 0;
    }

    private static int deleteBook(BookDao bookDao, String isbn, PrintStream out, PrintStream err) {
        if (!bookDao.deleteByIsbn(isbn)) {
            err.println("Book not found: " + isbn);
            return 1;
        }
        out.println("Deleted " + isbn);
        return 0;
    }
}
