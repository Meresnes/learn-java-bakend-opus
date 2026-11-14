package course.ch11.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Готовый код. Тело POST /api/auth/register. */
public record RegisterRequest(
        @NotBlank @Pattern(regexp = "[a-z0-9_]{3,30}", message = "3-30 lowercase letters, digits or _") String username,
        @NotBlank @Size(min = 8, max = 100) String password) {
}
