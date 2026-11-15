package course.ch01.classes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Урок 1. Банковский счёт: инкапсуляция, валидация, static.
 *
 * <p>Суммы хранятся в копейках ({@code long}). Каждая успешная операция записывается в историю:
 * пополнение — положительным числом, списание — отрицательным.
 *
 * <p>Тесты: {@code BankAccountTest}.
 */
public class BankAccount {

    /** Счётчик для генерации id. Общий для всех счетов, поэтому static. */
    private static final AtomicLong SEQUENCE = new AtomicLong();

    private final String id;
    private final String owner;
    private long balanceCents;
    private final List<Long> transactions = new ArrayList<>();

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. BankAccount — конструктор: создаёт счёт для владельца.
    // ════════════════════════════════════════════════════════════════
    public BankAccount(String owner) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. deposit — пополнение счёта.
    // ════════════════════════════════════════════════════════════════
    public void deposit(long amountCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. withdraw — списание со счёта.
    // ════════════════════════════════════════════════════════════════
    public void withdraw(long amountCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. transferTo — перевод на другой счёт.
    // ════════════════════════════════════════════════════════════════
    public void transferTo(BankAccount target, long amountCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. getTransactions — ИСПРАВЬ БАГ: историю счёта можно изменить снаружи.
    // ════════════════════════════════════════════════════════════════
    public List<Long> getTransactions() {
        return transactions;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. withInitialDeposit — фабричный метод: счёт с начальным взносом.
    // ════════════════════════════════════════════════════════════════
    public static BankAccount withInitialDeposit(String owner, long initialCents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. totalBalance — суммарный баланс нескольких счетов.
    // ════════════════════════════════════════════════════════════════
    public static long totalBalance(Collection<BankAccount> accounts) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }

    public String getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public long getBalanceCents() {
        return balanceCents;
    }
}
