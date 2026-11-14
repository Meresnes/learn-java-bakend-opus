package course.ch13.auth;

import jakarta.validation.constraints.NotBlank;

/** Готовый код. Тело POST /api/auth/login. */
public record LoginRequest(@NotBlank String username, @NotBlank String password) {
}
