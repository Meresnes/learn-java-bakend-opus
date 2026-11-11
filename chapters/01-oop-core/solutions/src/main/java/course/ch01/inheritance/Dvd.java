package course.ch01.inheritance;

public class Dvd extends LibraryItem {

    private final boolean newRelease;

    public Dvd(String title, boolean newRelease) {
        super(title);
        this.newRelease = newRelease;
    }

    @Override
    public int loanDays() {
        return newRelease ? 1 : 3;
    }
}
