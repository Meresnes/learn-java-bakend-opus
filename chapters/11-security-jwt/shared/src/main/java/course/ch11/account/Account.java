package course.ch11.account;

/**
 * Готовый код. Учётная запись.
 *
 * @param passwordHash хеш пароля (BCrypt), а не сам пароль: пароль в открытом виде нигде не хранится
 */
public record Account(String username, String passwordHash, Role role) {
}
