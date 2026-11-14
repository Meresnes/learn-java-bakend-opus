package course.ch10.check;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static course.ch10.check.StudentTests.check;
import static course.ch10.check.StudentTests.mutants;

/** Проверки урока 4. Этот файл менять не нужно. Нужен запущенный Docker. */
@DisplayName("Урок 4")
class Lesson4Check {

    @Test
    @DisplayName("Шаг 1 · BookSearchRepositoryTest: свой запрос на PostgreSQL в контейнере")
    void step01_search() {
        check("course.ch10.data.BookSearchRepositoryTest", mutants(
                "data-search-includes-unavailable", "поиск находит книги без свободных экземпляров",
                "data-search-case-sensitive", "поиск учитывает регистр букв"));
    }

    @Test
    @DisplayName("Шаг 2 · BookAuthorRepositoryTest: производный запрос с порядком")
    void step02_author() {
        check("course.ch10.data.BookAuthorRepositoryTest", mutants(
                "data-author-newest-first", "книги автора идут от новых к старым"));
    }
}
