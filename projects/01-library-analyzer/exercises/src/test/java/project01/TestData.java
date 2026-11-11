package project01;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Тестовые данные мини-проекта (те же, что в папке data/). Этот файл менять не нужно. */
final class TestData {

    static final String BOOKS_CSV = """
            # Каталог книг библиотеки
            id;title;author;genre;year
            b1;Clean Code;Robert Martin;PROGRAMMING;2008
            b2;Effective Java;Joshua Bloch;PROGRAMMING;2018
            b3;Dune;Frank Herbert;FICTION;1965
            b4;Sapiens;Yuval Harari;SCIENCE;2011
            b5;Children of Dune;Frank Herbert;FICTION;1976
            b6;SPQR;Mary Beard;HISTORY;2015
            """;

    static final String MEMBERS_CSV = """
            id;name;city
            m1;Ann;Moscow
            m2;Bob;Kazan
            m3;Kate;Moscow
            m4;Dan;Perm
            """;

    static final String LOANS_CSV = """
            # Пустая дата возврата означает, что книга ещё на руках
            bookId;memberId;borrowedOn;returnedOn
            b3;m1;2026-01-05;2026-01-15
            b3;m2;2026-01-20;2026-02-02
            b1;m1;2026-01-22;2026-02-10

            b2;m3;2026-02-01;
            b3;m3;2026-02-05;
            b4;m1;2026-02-10;2026-02-20
            b1;m2;2026-02-20;
            b5;m2;2026-02-25;
            """;

    static final List<Book> BOOKS = List.of(
            new Book("b1", "Clean Code", "Robert Martin", Genre.PROGRAMMING, 2008),
            new Book("b2", "Effective Java", "Joshua Bloch", Genre.PROGRAMMING, 2018),
            new Book("b3", "Dune", "Frank Herbert", Genre.FICTION, 1965),
            new Book("b4", "Sapiens", "Yuval Harari", Genre.SCIENCE, 2011),
            new Book("b5", "Children of Dune", "Frank Herbert", Genre.FICTION, 1976),
            new Book("b6", "SPQR", "Mary Beard", Genre.HISTORY, 2015));

    static final List<Member> MEMBERS = List.of(
            new Member("m1", "Ann", "Moscow"),
            new Member("m2", "Bob", "Kazan"),
            new Member("m3", "Kate", "Moscow"),
            new Member("m4", "Dan", "Perm"));

    static final List<Loan> LOANS = List.of(
            new Loan("b3", "m1", LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 15)),
            new Loan("b3", "m2", LocalDate.of(2026, 1, 20), LocalDate.of(2026, 2, 2)),
            new Loan("b1", "m1", LocalDate.of(2026, 1, 22), LocalDate.of(2026, 2, 10)),
            new Loan("b2", "m3", LocalDate.of(2026, 2, 1), null),
            new Loan("b3", "m3", LocalDate.of(2026, 2, 5), null),
            new Loan("b4", "m1", LocalDate.of(2026, 2, 10), LocalDate.of(2026, 2, 20)),
            new Loan("b1", "m2", LocalDate.of(2026, 2, 20), null),
            new Loan("b5", "m2", LocalDate.of(2026, 2, 25), null));

    static Library library() {
        return new Library(BOOKS, MEMBERS, LOANS);
    }

    /** Записывает три CSV-файла в указанную папку. */
    static void writeFiles(Path dir) {
        write(dir.resolve("books.csv"), BOOKS_CSV);
        write(dir.resolve("members.csv"), MEMBERS_CSV);
        write(dir.resolve("loans.csv"), LOANS_CSV);
    }

    static void write(Path file, String content) {
        try {
            Files.writeString(file, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private TestData() {
    }
}
