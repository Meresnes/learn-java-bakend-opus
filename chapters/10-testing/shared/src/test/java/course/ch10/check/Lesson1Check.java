package course.ch10.check;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static course.ch10.check.StudentTests.check;
import static course.ch10.check.StudentTests.mutants;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
class Lesson1Check {

    @Test
    @DisplayName("Шаг 1 · LateFeeBasicsTest: основные правила штрафа")
    void step01_basics() {
        check("course.ch10.fees.LateFeeBasicsTest", mutants(
                "fee-extra-day", "за первый платный день берётся плата за два дня",
                "fee-no-cap", "штраф не ограничен сверху"));
    }

    @Test
    @DisplayName("Шаг 2 · LateFeeErrorsTest: отрицательная просрочка")
    void step02_errors() {
        check("course.ch10.fees.LateFeeErrorsTest", mutants(
                "fee-negative-is-free", "отрицательная просрочка молча даёт штраф 0",
                "fee-negative-no-value", "в сообщении об ошибке нет переданного значения"));
    }

    @Test
    @DisplayName("Шаг 3 · LateFeeTableTest: таблица случаев с премиум-абонементом")
    void step03_table() {
        check("course.ch10.fees.LateFeeTableTest", mutants(
                "fee-premium-ignored", "премиум-абонемент не даёт скидки",
                "fee-premium-before-cap", "скидка считается до ограничения, и премиум-читатель платит до 50000"));
    }
}
