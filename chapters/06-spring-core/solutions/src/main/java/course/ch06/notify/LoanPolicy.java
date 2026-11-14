package course.ch06.notify;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** ЭТАЛОН к уроку 3, шаг 4. Правила выдачи из файла настроек. */
@Component
public class LoanPolicy {

    private final String libraryName;
    private final int loanDays;
    private final int maxBooks;

    public LoanPolicy(@Value("${library.name}") String libraryName,
                      @Value("${library.loan-days}") int loanDays,
                      @Value("${library.max-books:3}") int maxBooks) {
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
