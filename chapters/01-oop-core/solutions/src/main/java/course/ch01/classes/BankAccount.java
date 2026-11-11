package course.ch01.classes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** Эталон к уроку 1. */
public class BankAccount {

    private static final AtomicLong SEQUENCE = new AtomicLong();

    private final String id;
    private final String owner;
    private long balanceCents;
    private final List<Long> transactions = new ArrayList<>();

    public BankAccount(String owner) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Owner is required");
        }
        this.owner = owner.strip();
        this.id = "ACC-" + SEQUENCE.incrementAndGet();
    }

    public void deposit(long amountCents) {
        requirePositive(amountCents);
        balanceCents += amountCents;
        transactions.add(amountCents);
    }

    public void withdraw(long amountCents) {
        requirePositive(amountCents);
        if (amountCents > balanceCents) {
            throw new IllegalStateException(
                    "Insufficient funds: balance=" + balanceCents + ", requested=" + amountCents);
        }
        balanceCents -= amountCents;
        transactions.add(-amountCents);
    }

    public void transferTo(BankAccount target, long amountCents) {
        if (target == null || target == this) {
            throw new IllegalArgumentException("Invalid transfer target");
        }
        // Сначала списываем: если денег нет, исключение вылетит до изменения получателя.
        this.withdraw(amountCents);
        target.deposit(amountCents);
    }

    public List<Long> getTransactions() {
        return List.copyOf(transactions);
    }

    public static BankAccount withInitialDeposit(String owner, long initialCents) {
        BankAccount account = new BankAccount(owner);
        account.deposit(initialCents);
        return account;
    }

    public static long totalBalance(Collection<BankAccount> accounts) {
        long total = 0;
        for (BankAccount account : accounts) {
            total += account.getBalanceCents();
        }
        return total;
    }

    // Приватный helper: убирает дублирование проверок.
    private static void requirePositive(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amountCents);
        }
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
