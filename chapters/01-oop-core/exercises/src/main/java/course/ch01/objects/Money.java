package course.ch01.objects;

// ════════════════════════════════════════════════════════════════
// ШАГ 4. Money — неизменяемые деньги: конструктор, plus, times, toString.
// ════════════════════════════════════════════════════════════════
public record Money(long cents, String currency) {

    public Money {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    /** Готовая фабрика: {@code Money.rub(1234)} → 12.34 RUB. */
    public static Money rub(long cents) {
        return new Money(cents, "RUB");
    }

    /**
     * Сложение. Валюты различаются → {@code IllegalArgumentException}.
     * Возвращает НОВЫЙ объект, this не меняется (его и нельзя изменить: поля final).
     */
    public Money plus(Money other) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    /** Умножение на количество: {@code Money.rub(250).times(3)} → 7.50 RUB. */
    public Money times(int quantity) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    /**
     * Переопределить toString: {@code "12.34 RUB"}, {@code "-0.50 USD"}.
     */
    @Override
    public String toString() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }
}
