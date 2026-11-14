package course.ch01.classes;

import com.sun.jdi.Value;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
        if (owner == null || owner.isBlank()) {

           throw new IllegalArgumentException("Owner is empty!!");
        }

        this.owner = owner.strip();
        id = "ACC-" + BankAccount.SEQUENCE.getAndIncrement();
        balanceCents = 0;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. deposit — пополнение счёта.
    // ════════════════════════════════════════════════════════════════
    public void deposit(long amountCents) {
        // твой код здесь ↓
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Неверная сумма платежа");
        }

        try {
            balanceCents += amountCents;
            transactions.add(amountCents);
        } catch (Exception e) {
            throw e;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. withdraw — списание со счёта.
    // ════════════════════════════════════════════════════════════════
    public void withdraw(long amountCents) {
        // твой код здесь ↓
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Неверная сумма снятия");
        }

        if (amountCents > balanceCents) {
            throw new IllegalStateException("Insufficient funds");
        }

        try {
            balanceCents -= amountCents;

            transactions.add(-amountCents);

        } catch (Exception e) {
            throw e;
        }

    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. transferTo — перевод на другой счёт.
    // ════════════════════════════════════════════════════════════════
    public void transferTo(BankAccount target, long amountCents) {
        // твой код здесь ↓
        if (amountCents <= 0 || target == null || target == this){
            throw new IllegalArgumentException("Не корректная сумма");
        }

        this.withdraw(amountCents);
        target.deposit(amountCents);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. getTransactions — ИСПРАВЬ БАГ: историю счёта можно изменить снаружи.
    // ════════════════════════════════════════════════════════════════
    public List<Long> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. withInitialDeposit — фабричный метод: счёт с начальным взносом.
    // ════════════════════════════════════════════════════════════════
    public static BankAccount withInitialDeposit(String owner, long initialCents) {

        if (owner == null) {
            throw new IllegalArgumentException("Нет овнера");
        }

        BankAccount ba = new BankAccount(owner);
        ba.deposit(initialCents);

        return ba;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. totalBalance — суммарный баланс нескольких счетов.
    // ════════════════════════════════════════════════════════════════
    public static long totalBalance(Collection<BankAccount> accounts) {
        // твой код здесь ↓
        long summ = 0;

        for (BankAccount acc: accounts) {
            if (acc != null) {
                summ += acc.balanceCents;
            }
        }

        return summ;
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
