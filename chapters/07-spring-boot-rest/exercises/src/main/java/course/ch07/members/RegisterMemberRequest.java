package course.ch07.members;

/**
 * Данные для регистрации читателя.
 *
 * УРОК 3, ШАГ 3. Добавь правила проверки. Состав record менять не нужно.
 * Теория и задания: chapters/07-spring-boot-rest/theory/03-dto-validation.md
 */
public record RegisterMemberRequest(String name, String email, String password) {
}
