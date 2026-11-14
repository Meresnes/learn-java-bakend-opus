package course.ch10.fees;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Урок 1, шаг 1. Основные правила штрафа. */
class LateFeeBasicsTest {

    private final LateFeeCalculator calculator = new LateFeeCalculator();

    @Test
    @DisplayName("сдана вовремя — штрафа нет")
    void noFeeWhenReturnedOnTime() {
        assertThat(calculator.fee(0, false)).isZero();
    }

    @Test
    @DisplayName("первые три дня просрочки бесплатны")
    void gracePeriodIsFree() {
        assertThat(calculator.fee(1, false)).isZero();
        assertThat(calculator.fee(3, false)).isZero();
    }

    @Test
    @DisplayName("после льготных дней — 1000 копеек за каждый день")
    void chargesEachDayAfterGracePeriod() {
        assertThat(calculator.fee(4, false)).isEqualTo(1_000);
        assertThat(calculator.fee(10, false)).isEqualTo(7_000);
    }

    @Test
    @DisplayName("штраф не больше 50000 копеек")
    void feeIsCapped() {
        assertThat(calculator.fee(53, false)).isEqualTo(50_000);
        assertThat(calculator.fee(400, false)).isEqualTo(50_000);
    }
}
