package course.ch04;

import java.time.LocalDate;

/**
 * УРОК 2, ШАГИ 1–4. Пользователь в ответе API.
 *
 * Теория и задания: chapters/04-jackson-json-xml/theory/02-json-annotations.md
 * Проверка шага:    ./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest.step01*"
 *
 * Добавь аннотации Jackson, чтобы JSON получился таким, как описано в уроке.
 * Состав и имена компонентов record менять не нужно.
 */
public record UserDto(
        long id,
        String fullName,
        String email,
        String password,
        LocalDate birthDate,
        String phone,
        Role role) {
}
