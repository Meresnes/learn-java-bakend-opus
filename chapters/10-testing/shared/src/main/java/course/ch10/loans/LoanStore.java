package course.ch10.loans;

/** Готовый код урока 2. Хранилище выдач. Реализации в этом уроке нет: в тестах его заменяет мок. */
public interface LoanStore {

    /** Сохраняет выдачу и возвращает её же с выданным id. */
    Loan save(Loan loan);
}
