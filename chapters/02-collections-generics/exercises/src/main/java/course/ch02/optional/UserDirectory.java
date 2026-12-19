package course.ch02.optional;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Урок 4. Справочник пользователей — прообраз репозитория из Spring Data.
 * Во всех задачах старайся обойтись без {@code isPresent()} + {@code get()}:
 * используй map / flatMap / filter / orElse / orElseThrow.
 */
public class UserDirectory {

    private final Map<Long, User> byId = new HashMap<>();

    public UserDirectory(Collection<User> users) {
        for (User u : users) {
            byId.put(u.id(), u);
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. findById — поиск пользователя по id.
    // ════════════════════════════════════════════════════════════════
    public Optional<User> findById(long id) {
       return Optional.ofNullable(byId.get(id));
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. findByEmail — поиск пользователя по e-mail.
    // ════════════════════════════════════════════════════════════════
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }

        for (User u : byId.values()) {
            if (u.email().equalsIgnoreCase(email.strip())) {
                return Optional.of(u);
            }
        }

        return Optional.empty();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. displayNameOf — имя пользователя для показа в интерфейсе.
    // ════════════════════════════════════════════════════════════════
    public String displayNameOf(long id) {
       return findById(id).map(u ->
               Optional.ofNullable(u.displayName())
                       .filter(name -> !name.isBlank())
                       .orElse(u.email())
       ).orElse("unknown");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. managerOf — руководитель пользователя.
    // ════════════════════════════════════════════════════════════════
    public Optional<User> managerOf(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. requireById — пользователь или исключение.
    // ════════════════════════════════════════════════════════════════
    public User requireById(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6. emailDomainOf — ИСПРАВЬ БАГ: метод падает, если пользователя нет.
    // ════════════════════════════════════════════════════════════════
    public Optional<String> emailDomainOf(long id) {
        User user = findById(id).get();
        return Optional.of(user.email().substring(user.email().indexOf('@') + 1));
    }
}
