package course.ch01.inheritance;

/** Готовый пример наследника. По его образцу сделай {@link Magazine} и {@link Dvd}. */
public class Book extends LibraryItem {

    public Book(String title) {
        super(title);
    }

    @Override
    public int loanDays() {
        return 21;
    }
}
