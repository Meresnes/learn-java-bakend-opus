package course.ch01.inheritance;

// ════════════════════════════════════════════════════════════════
// ШАГ 1. Magazine — журнал: срок выдачи 7 дней.
// ════════════════════════════════════════════════════════════════
public class Magazine extends LibraryItem {

    public Magazine(String title) {
        super(title);
    }

    @Override
    public int loanDays() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
