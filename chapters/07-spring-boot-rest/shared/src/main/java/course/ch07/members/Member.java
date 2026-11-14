package course.ch07.members;

import java.time.LocalDate;

/**
 * Готовый код. Читатель — так он хранится внутри приложения.
 * В нём есть хеш пароля, который ни в коем случае нельзя отдавать клиенту.
 */
public record Member(Long id, String name, String email, String passwordHash, LocalDate registeredOn) {
}
