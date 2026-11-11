package course.ch01.inheritance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 2 · Наследование и интерфейсы")
class InheritanceTest {

    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);

    @Test
    @DisplayName("Шаг 1 · Magazine и Dvd переопределяют loanDays")
    void step01_loanDays() {
        assertThat(new Book("Clean Code").loanDays()).isEqualTo(21);
        assertThat(new Magazine("Wired").loanDays()).isEqualTo(7);
        assertThat(new Dvd("Matrix", false).loanDays()).isEqualTo(3);
        assertThat(new Dvd("Dune 3", true).loanDays()).as("новинка — 1 день").isEqualTo(1);
    }

    @Test
    @DisplayName("Шаг 1 · полиморфизм — работа через тип LibraryItem")
    void step01_polymorphism() {
        List<LibraryItem> items = List.of(new Book("A"), new Magazine("B"), new Dvd("C", false));
        int sum = 0;
        for (LibraryItem item : items) {
            sum += item.loanDays();
        }
        assertThat(sum).isEqualTo(21 + 7 + 3);
    }

    @Test
    @DisplayName("Шаг 2 · dueDate")
    void step02_dueDate() {
        assertThat(new Book("A").dueDate(JAN_1)).isEqualTo(LocalDate.of(2026, 1, 22));
        assertThat(new Magazine("B").dueDate(JAN_1)).isEqualTo(LocalDate.of(2026, 1, 8));
    }

    @Test
    @DisplayName("Шаг 2 · overdueDays и isOverdue")
    void step02_overdue() {
        Magazine m = new Magazine("Wired");
        assertThat(m.overdueDays(JAN_1, LocalDate.of(2026, 1, 5))).as("ещё не срок").isZero();
        assertThat(m.overdueDays(JAN_1, LocalDate.of(2026, 1, 8))).as("последний день — не просрочка").isZero();
        assertThat(m.overdueDays(JAN_1, LocalDate.of(2026, 1, 10))).isEqualTo(2);
        assertThat(m.isOverdue(JAN_1, LocalDate.of(2026, 1, 8))).isFalse();
        assertThat(m.isOverdue(JAN_1, LocalDate.of(2026, 1, 9))).isTrue();
    }

    @Test
    @DisplayName("Шаг 3 · FlatDailyFee")
    void step03_flatDailyFee() {
        FeePolicy fee = new FlatDailyFee(50);
        assertThat(fee.feeCents(3)).isEqualTo(150);
        assertThat(fee.feeCents(0)).isZero();
        assertThat(fee.feeCents(-2)).as("отрицательная просрочка — без штрафа").isZero();
        assertThatThrownBy(() -> new FlatDailyFee(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 4 · default-метод totalFeeCents")
    void step04_totalFeeCents() {
        assertThat(new FlatDailyFee(10).totalFeeCents(List.of(1L, 0L, 3L))).isEqualTo(40);
        assertThat(FeePolicy.noFee().totalFeeCents(List.of(5L, 10L))).as("работает и для лямбды").isZero();
        assertThat(new FlatDailyFee(10).totalFeeCents(List.of())).isZero();
    }

    @Test
    @DisplayName("Шаг 5 · CappedFee — композиция")
    void step05_cappedFee() {
        FeePolicy capped = new CappedFee(new FlatDailyFee(100), 500);
        assertThat(capped.feeCents(3)).isEqualTo(300);
        assertThat(capped.feeCents(10)).isEqualTo(500);
        FeePolicy cappedLambda = new CappedFee(days -> days * days, 50);
        assertThat(cappedLambda.feeCents(5)).as("обёртка работает с любой политикой").isEqualTo(25);
        assertThat(cappedLambda.feeCents(8)).isEqualTo(50);
        assertThatThrownBy(() -> new CappedFee(null, 10)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new CappedFee(FeePolicy.noFee(), -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 6 ★ · FeeCalculator.totalFee")
    void step06_feeCalculator() {
        Map<LibraryItem, LocalDate> loans = new LinkedHashMap<>();
        loans.put(new Book("Clean Code"), JAN_1);                      // срок 22.01, просрочка 9 дней
        loans.put(new Magazine("Wired"), LocalDate.of(2026, 1, 30));   // не просрочен
        loans.put(new Dvd("Matrix", true), LocalDate.of(2026, 1, 28)); // срок 29.01, просрочка 2 дня
        LocalDate today = LocalDate.of(2026, 1, 31);

        assertThat(new FeeCalculator(new FlatDailyFee(10)).totalFee(loans, today)).isEqualTo(90 + 0 + 20);
        assertThat(new FeeCalculator(FeePolicy.noFee()).totalFee(loans, today)).isZero();
        assertThat(new FeeCalculator(new FlatDailyFee(10)).totalFee(Map.of(), today)).isZero();
    }
}
