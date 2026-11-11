package course.ch02.optional;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public class UserDirectory {

    private final Map<Long, User> byId = new HashMap<>();

    public UserDirectory(Collection<User> users) {
        for (User u : users) {
            byId.put(u.id(), u);
        }
    }

    public Optional<User> findById(long id) {
        return Optional.ofNullable(byId.get(id));
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String normalized = email.strip();
        for (User u : byId.values()) {
            if (u.email().equalsIgnoreCase(normalized)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public String displayNameOf(long id) {
        return findById(id)
                .map(u -> Optional.ofNullable(u.displayName())
                        .filter(name -> !name.isBlank())
                        .orElse(u.email()))
                .orElse("unknown");
    }

    public Optional<User> managerOf(long id) {
        // map(User::managerId): Long или null → Optional<Long> / empty
        // flatMap(findById): findById сам возвращает Optional, иначе было бы Optional<Optional<User>>
        return findById(id)
                .map(User::managerId)
                .flatMap(this::findById);
    }

    public User requireById(long id) {
        return findById(id).orElseThrow(() -> new NoSuchElementException("User not found: " + id));
    }

    public Optional<String> emailDomainOf(long id) {
        return findById(id)
                .map(User::email)
                .map(email -> email.substring(email.indexOf('@') + 1));
    }
}
