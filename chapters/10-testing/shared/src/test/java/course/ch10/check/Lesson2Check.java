package course.ch10.check;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static course.ch10.check.StudentTests.check;
import static course.ch10.check.StudentTests.mutants;

/** Проверки урока 2. Этот файл менять не нужно. */
@DisplayName("Урок 2")
class Lesson2Check {

    @Test
    @DisplayName("Шаг 1 · LoanServiceStubbingTest: результат и исключения")
    void step01_stubbing() {
        check("course.ch10.loans.LoanServiceStubbingTest", mutants(
                "loan-due-in-week", "срок выдачи 7 дней вместо 14",
                "loan-zero-copies-allowed", "книгу без свободных экземпляров всё равно выдают"));
    }

    @Test
    @DisplayName("Шаг 2 · LoanServiceVerifyTest: что сервис вызвал и чего не вызвал")
    void step02_verify() {
        check("course.ch10.loans.LoanServiceVerifyTest", mutants(
                "loan-no-notification", "читатель не получает уведомление",
                "loan-saves-before-check", "при отказе выдача и каталог уже успели сохраниться"));
    }

    @Test
    @DisplayName("Шаг 3 · LoanServiceCaptorTest: что именно сохранено")
    void step03_captor() {
        check("course.ch10.loans.LoanServiceCaptorTest", mutants(
                "loan-copies-not-decremented", "в каталоге не уменьшается число свободных экземпляров",
                "loan-member-and-book-swapped", "в сохранённой выдаче перепутаны книга и читатель"));
    }
}
