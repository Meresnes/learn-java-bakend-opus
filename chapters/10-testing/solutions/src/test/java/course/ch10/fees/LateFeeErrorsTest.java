package course.ch10.fees;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Урок 1, шаг 2. Ошибки. */
class LateFeeErrorsTest {

    private final LateFeeCalculator calculator = new LateFeeCalculator();

    @Test
    @DisplayName("отрицательная просрочка — IllegalArgumentException с переданным значением")
    void negativeDaysAreRejected() {
        assertThatThrownBy(() -> calculator.fee(-1, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("-1");
        assertThatThrownBy(() -> calculator.fee(-30, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("-30");
    }
}
