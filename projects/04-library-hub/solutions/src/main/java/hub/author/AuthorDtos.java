package hub.author;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthorDtos {

    public record AuthorRequest(@NotBlank @Size(max = 200) String name) {
    }

    public record AuthorResponse(long id, String name) {
        public static AuthorResponse of(Author author) {
            return new AuthorResponse(author.getId(), author.getName());
        }
    }

    private AuthorDtos() {
    }
}
