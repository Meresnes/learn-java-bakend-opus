package course.ch01.classes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 1 · BankAccount")
class BankAccountTest {

    @Test
    @DisplayName("Шаг 1 · конструктор — owner, id, нулевой баланс")
    void step01_constructor() {
        BankAccount a = new BankAccount("  Ann ");
        BankAccount b = new BankAccount("Bob");
        assertThat(a.getOwner()).as("пробелы по краям убраны").isEqualTo("Ann");
        assertThat(a.getId()).startsWith("ACC-");
        assertThat(a.getId()).as("у разных счетов разные id").isNotEqualTo(b.getId());
        assertThat(a.getBalanceCents()).isZero();
    }

    @Test
    @DisplayName("Шаг 1 · конструктор — валидация owner")
    void step01_constructorValidation() {
        assertThatThrownBy(() -> new BankAccount(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BankAccount("  ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 2 · deposit")
    void step02_deposit() {
        BankAccount a = new BankAccount("Ann");
        a.deposit(1000);
        a.deposit(250);
        assertThat(a.getBalanceCents()).isEqualTo(1250);
        assertThat(a.getTransactions()).containsExactly(1000L, 250L);
        assertThatThrownBy(() -> a.deposit(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> a.deposit(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 3 · withdraw — успешное списание")
    void step03_withdraw() {
        BankAccount a = new BankAccount("Ann");
        a.deposit(1000);
        a.withdraw(300);
        assertThat(a.getBalanceCents()).isEqualTo(700);
        assertThat(a.getTransactions()).containsExactly(1000L, -300L);
    }

    @Test
    @DisplayName("Шаг 3 · withdraw — недостаточно средств и неверная сумма")
    void step03_withdrawErrors() {
        BankAccount a = new BankAccount("Ann");
        a.deposit(100);
        assertThatThrownBy(() -> a.withdraw(101))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient funds");
        assertThatThrownBy(() -> a.withdraw(0)).isInstanceOf(IllegalArgumentException.class);
        assertThat(a.getBalanceCents()).as("после ошибки баланс не меняется").isEqualTo(100);
        assertThat(a.getTransactions()).as("ошибочные операции не пишутся в историю").containsExactly(100L);
    }

    @Test
    @DisplayName("Шаг 4 · transferTo — успешный перевод")
    void step04_transfer() {
        BankAccount a = new BankAccount("Ann");
        BankAccount b = new BankAccount("Bob");
        a.deposit(1000);
        a.transferTo(b, 400);
        assertThat(a.getBalanceCents()).isEqualTo(600);
        assertThat(b.getBalanceCents()).isEqualTo(400);
    }

    @Test
    @DisplayName("Шаг 4 · transferTo — ошибки не меняют получателя")
    void step04_transferErrors() {
        BankAccount a = new BankAccount("Ann");
        BankAccount b = new BankAccount("Bob");
        a.deposit(100);
        assertThatThrownBy(() -> a.transferTo(b, 500)).isInstanceOf(IllegalStateException.class);
        assertThat(b.getBalanceCents()).as("получатель не должен получить деньги, если списание не удалось").isZero();
        assertThatThrownBy(() -> a.transferTo(a, 10)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> a.transferTo(null, 10)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 5 · getTransactions не даёт изменить историю снаружи (исправить баг)")
    void step05_transactionsAreProtected() {
        BankAccount a = new BankAccount("Ann");
        a.deposit(100);
        List<Long> leaked = a.getTransactions();
        try {
            leaked.clear();
            leaked.add(999_999L);
        } catch (UnsupportedOperationException expected) {
            // неизменяемый список — это правильное поведение
        }
        assertThat(a.getTransactions()).as("история счёта не должна меняться через возвращённый список")
                .containsExactly(100L);
    }

    @Test
    @DisplayName("Шаг 6 ★ · withInitialDeposit и totalBalance")
    void step06_factoryAndTotal() {
        BankAccount a = BankAccount.withInitialDeposit("Ann", 10_000);
        BankAccount b = BankAccount.withInitialDeposit("Bob", 2_500);
        assertThat(a.getBalanceCents()).isEqualTo(10_000);
        assertThat(a.getTransactions()).containsExactly(10_000L);
        assertThat(BankAccount.totalBalance(List.of(a, b))).isEqualTo(12_500);
        assertThat(BankAccount.totalBalance(List.of())).isZero();
    }
}
