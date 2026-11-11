package course.ch03;

import java.time.LocalDate;
import java.util.List;

/** Тестовые данные главы 03. Этот файл менять не нужно. */
final class Fixtures {

    static final Book CLEAN_CODE = new Book("Clean Code", "Robert Martin", 2008, Genre.PROGRAMMING, 3500, 4.4, List.of("java", "craft"));
    static final Book EFFECTIVE_JAVA = new Book("Effective Java", "Joshua Bloch", 2018, Genre.PROGRAMMING, 4200, 4.7, List.of("java"));
    static final Book DUNE = new Book("Dune", "Frank Herbert", 1965, Genre.FICTION, 1500, 4.3, List.of("scifi", "classic"));
    static final Book CLEAN_ARCH = new Book("Clean Architecture", "Robert Martin", 2017, Genre.PROGRAMMING, 3900, 4.2, List.of("architecture", "craft"));
    static final Book SAPIENS = new Book("Sapiens", "Yuval Harari", 2011, Genre.SCIENCE, 2500, 4.4, List.of("history"));
    static final Book CHILDREN_OF_DUNE = new Book("Children of Dune", "Frank Herbert", 1976, Genre.FICTION, 1500, 3.9, List.of("scifi"));

    static final List<Book> BOOKS = List.of(CLEAN_CODE, EFFECTIVE_JAVA, DUNE, CLEAN_ARCH, SAPIENS, CHILDREN_OF_DUNE);

    static final Loan L1 = new Loan("Clean Code", "ann", LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 15));
    static final Loan L2 = new Loan("Dune", "bob", LocalDate.of(2026, 1, 20), null);
    static final Loan L3 = new Loan("Sapiens", "ann", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 21));
    static final Loan L4 = new Loan("Effective Java", "kate", LocalDate.of(2026, 2, 10), null);
    static final Loan L5 = new Loan("Children of Dune", "bob", LocalDate.of(2026, 2, 25), null);

    /** Специально не по порядку дат. */
    static final List<Loan> LOANS = List.of(L4, L1, L5, L3, L2);

    private Fixtures() {
    }
}
