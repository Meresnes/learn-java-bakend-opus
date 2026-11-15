package course.ch01.inheritance;

// ════════════════════════════════════════════════════════════════
// ШАГ 1. Dvd — DVD: срок выдачи 3 дня, для новинок 1 день.
// ════════════════════════════════════════════════════════════════
public class Dvd extends LibraryItem {
    private Boolean newRelease = false;

    public Dvd(String title, boolean newRelease) {
        super(title);

        this.newRelease = newRelease;
    }

    @Override
    public int loanDays() {
        if (newRelease) {
            return 1;
        }

        return 3;
    }
}
