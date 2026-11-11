package course.ch01.enums;

public enum LoanStatus {
    ACTIVE,
    OVERDUE,
    RETURNED,
    LOST;

    public boolean isFinal() {
        return switch (this) {
            case RETURNED, LOST -> true;
            case ACTIVE, OVERDUE -> false;
        };
    }

    public boolean canTransitionTo(LoanStatus next) {
        return switch (this) {
            case ACTIVE -> next == OVERDUE || next == RETURNED || next == LOST;
            case OVERDUE -> next == RETURNED || next == LOST;
            case RETURNED, LOST -> false;
        };
    }
}
