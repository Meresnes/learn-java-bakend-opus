package hub.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO регистрации и входа. */
public final class AuthDtos {

    public record RegisterRequest(
            @NotBlank @Pattern(regexp = "[a-z0-9_]{3,30}", message = "3-30 lowercase letters, digits or _") String username,
            @NotBlank @Size(min = 8, max = 100) String password) {
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record UserResponse(long id, String username, Role role) {
        static UserResponse of(User user) {
            return new UserResponse(user.getId(), user.getUsername(), user.getRole());
        }
    }

    public record TokenResponse(String token, long expiresIn, String username, Role role) {
    }

    private AuthDtos() {
    }
}
