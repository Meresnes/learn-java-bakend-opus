package course.ch06.domain;

import java.util.List;

/** Готовый код. Исходный каталог для уроков. */
public final class SampleData {

    public static final String CLEAN_CODE = "9780132350884";
    public static final String DUNE = "9780441013593";
    public static final String SAPIENS = "9780062316097";

    public static List<Book> books() {
        return List.of(
                new Book(CLEAN_CODE, "Clean Code", 2),
                new Book(DUNE, "Dune", 1),
                new Book(SAPIENS, "Sapiens", 0));
    }

    private SampleData() {
    }
}
