package course.ch01.enums;

import course.ch01.enums.LoanEvent.Borrowed;
import course.ch01.enums.LoanEvent.Lost;
import course.ch01.enums.LoanEvent.Returned;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static course.ch01.enums.LoanStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 4 · enum и sealed")
class EnumsTest {

    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);

    @Test
    @DisplayName("Шаг 1 · LoanStatus.isFinal")
    void step01_isFinal() {
        assertThat(RETURNED.isFinal()).isTrue();
        assertThat(LOST.isFinal()).isTrue();
        assertThat(ACTIVE.isFinal()).isFalse();
        assertThat(OVERDUE.isFinal()).isFalse();
    }

    @Test
    @DisplayName("Шаг 1 · LoanStatus.canTransitionTo")
    void step01_transitions() {
        assertThat(ACTIVE.canTransitionTo(OVERDUE)).isTrue();
        assertThat(ACTIVE.canTransitionTo(RETURNED)).isTrue();
        assertThat(ACTIVE.canTransitionTo(LOST)).isTrue();
        assertThat(OVERDUE.canTransitionTo(RETURNED)).isTrue();
        assertThat(OVERDUE.canTransitionTo(LOST)).isTrue();
        assertThat(OVERDUE.canTransitionTo(ACTIVE)).as("назад нельзя").isFalse();
        assertThat(ACTIVE.canTransitionTo(ACTIVE)).as("в себя нельзя").isFalse();
        for (LoanStatus next : LoanStatus.values()) {
            assertThat(RETURNED.canTransitionTo(next)).as("из RETURNED никуда").isFalse();
            assertThat(LOST.canTransitionTo(next)).as("из LOST никуда").isFalse();
        }
    }

    @Test
    @DisplayName("Шаг 2 · MembershipLevel.applyDiscount")
    void step02_discount() {
        assertThat(MembershipLevel.BASIC.applyDiscount(1000)).isEqualTo(1000);
        assertThat(MembershipLevel.STUDENT.applyDiscount(1000)).isEqualTo(500);
        assertThat(MembershipLevel.PREMIUM.applyDiscount(999)).as("округление вниз").isEqualTo(799);
    }

    @Test
    @DisplayName("Шаг 3 · MembershipLevel.fromCode")
    void step03_fromCode() {
        assertThat(MembershipLevel.fromCode(" premium ")).isEqualTo(MembershipLevel.PREMIUM);
        assertThat(MembershipLevel.fromCode("Student")).isEqualTo(MembershipLevel.STUDENT);
        assertThatThrownBy(() -> MembershipLevel.fromCode("gold"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unknown membership level: gold");
        assertThatThrownBy(() -> MembershipLevel.fromCode(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Шаг 4 · LoanEvents.describe")
    void step04_describe() {
        assertThat(LoanEvents.describe(new Borrowed("b1", JAN_1))).isEqualTo("Borrowed b1 on 2026-01-01");
        assertThat(LoanEvents.describe(new Returned("b1", 0))).isEqualTo("Returned b1");
        assertThat(LoanEvents.describe(new Returned("b1", 3))).isEqualTo("Returned b1 (overdue 3 days)");
        assertThat(LoanEvents.describe(new Lost("b1", 1500))).isEqualTo("Lost b1");
    }

    @Test
    @DisplayName("Шаг 5 · LoanEvents.fee")
    void step05_fee() {
        assertThat(LoanEvents.fee(new Borrowed("b1", JAN_1))).isZero();
        assertThat(LoanEvents.fee(new Returned("b1", 0))).isZero();
        assertThat(LoanEvents.fee(new Returned("b1", 4))).isEqualTo(40);
        assertThat(LoanEvents.fee(new Lost("b1", 1000))).isEqualTo(1500);
    }

    @Test
    @DisplayName("Шаг 6 ★ · LoanEvents.totalFee")
    void step06_totalFee() {
        assertThat(LoanEvents.totalFee(List.of(new Borrowed("b1", JAN_1), new Returned("b1", 2)))).isEqualTo(20);
        assertThat(LoanEvents.totalFee(List.of(new Borrowed("b1", JAN_1), new Lost("b1", 1000)))).isEqualTo(1500);
        assertThat(LoanEvents.totalFee(List.of())).isZero();
        assertThatThrownBy(() -> LoanEvents.totalFee(List.of(
                new Borrowed("b1", JAN_1), new Lost("b1", 1000), new Returned("b1", 0))))
                .isInstanceOf(IllegalStateException.class);
    }
}
