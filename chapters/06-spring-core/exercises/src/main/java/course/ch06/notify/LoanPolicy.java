package course.ch06.notify;

/**
 * Правила выдачи книг.
 *
 * УРОК 3, ШАГ 4. Значения должны браться из файла настроек ch06/library.properties.
 * Код методов менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/03-many-implementations.md
 */
public class LoanPolicy {

    private final String libraryName;
    private final int loanDays;
    private final int maxBooks;

    public LoanPolicy(String libraryName, int loanDays, int maxBooks) {
        this.libraryName = libraryName;
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
    }

    public String libraryName() {
        return libraryName;
    }

    public int loanDays() {
        return loanDays;
    }

    public int maxBooks() {
        return maxBooks;
    }
}
