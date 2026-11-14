package course.ch11.account;

/** Готовый код. Учётная запись в ответе API: без хеша пароля. */
public record AccountResponse(String username, Role role) {
}
