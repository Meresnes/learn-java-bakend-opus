package course.ch02.optional;

/**
 * Готовый код. Пользователь.
 *
 * @param displayName может быть {@code null} или пустым (пользователь не заполнил)
 * @param managerId   может быть {@code null} (нет руководителя)
 */
public record User(long id, String email, String displayName, Long managerId) {
}
