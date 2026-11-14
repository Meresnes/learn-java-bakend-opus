package course.ch10.check;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static course.ch10.check.StudentTests.check;
import static course.ch10.check.StudentTests.mutants;

/** Проверки урока 3. Этот файл менять не нужно. */
@DisplayName("Урок 3")
class Lesson3Check {

    @Test
    @DisplayName("Шаг 1 · BookControllerGetTest: GET книги и 404")
    void step01_get() {
        check("course.ch10.web.BookControllerGetTest", mutants(
                "web-missing-is-ok", "на несуществующую книгу отвечают 200 с пустым телом",
                "web-not-found-is-500", "«книга не найдена» превращается в 500"));
    }

    @Test
    @DisplayName("Шаг 2 · BookControllerCreateTest: POST и проверка тела")
    void step02_create() {
        check("course.ch10.web.BookControllerCreateTest", mutants(
                "web-create-returns-200", "создание отвечает 200 без заголовка Location",
                "web-create-not-validated", "тело запроса не проверяется и пустое название уходит в сервис"));
    }
}
