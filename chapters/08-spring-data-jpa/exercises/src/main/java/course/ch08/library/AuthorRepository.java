package course.ch08.library;

import java.util.List;

/**
 * УРОК 1, ШАГИ 2–3. Репозиторий авторов.
 *
 * Теория и задания: chapters/08-spring-data-jpa/theory/01-entities-repositories.md
 * Проверка шага:    ./gradlew :ch08-spring-data-jpa:test --tests "*EntitiesTest.step02*"
 *
 * Методы ниже — временные заглушки (default-методы с телом). В шаге 3 каждую заглушку
 * нужно заменить настоящим методом репозитория, без тела.
 */
public interface AuthorRepository {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Авторы страны, по имени.
    // ════════════════════════════════════════════════════════════════
    default List<Author> findByCountryOrderByNameAsc(String country) {
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Авторы, в имени которых есть текст, без учёта регистра.
    // ════════════════════════════════════════════════════════════════
    default List<Author> findByNameContainingIgnoreCase(String namePart) {
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Есть ли автор с таким именем, без учёта регистра.
    // ════════════════════════════════════════════════════════════════
    default boolean existsByNameIgnoreCase(String name) {
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }
}
