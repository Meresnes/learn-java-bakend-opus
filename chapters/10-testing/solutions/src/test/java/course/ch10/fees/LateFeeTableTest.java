package course.ch10.fees;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Урок 1, шаг 3. Таблица случаев, включая премиум-абонемент. */
class LateFeeTableTest {

    private final LateFeeCalculator calculator = new LateFeeCalculator();

    @ParameterizedTest(name = "{0} дн., премиум {1} → {2} коп.")
    @CsvSource({
            "0,   false, 0",
            "3,   true,  0",
            "4,   false, 1000",
            "4,   true,  500",
            "13,  true,  5000",
            "53,  false, 50000",
            "53,  true,  25000",
            "200, true,  25000",
    })
    void fee(int daysLate, boolean premium, long expectedCents) {
        assertThat(calculator.fee(daysLate, premium)).isEqualTo(expectedCents);
    }
}
