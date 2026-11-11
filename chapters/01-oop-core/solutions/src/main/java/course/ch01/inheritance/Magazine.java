package course.ch01.inheritance;

public class Magazine extends LibraryItem {

    public Magazine(String title) {
        super(title);
    }

    @Override
    public int loanDays() {
        return 7;
    }
}
