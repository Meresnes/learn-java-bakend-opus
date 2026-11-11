package course.ch01.inheritance;

// ════════════════════════════════════════════════════════════════
// ШАГ 1. Dvd — DVD: срок выдачи 3 дня, для новинок 1 день.
// ════════════════════════════════════════════════════════════════
public class Dvd extends LibraryItem {

    public Dvd(String title, boolean newRelease) {
        super(title);
        // твой код здесь ↓
    }

    @Override
    public int loanDays() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
