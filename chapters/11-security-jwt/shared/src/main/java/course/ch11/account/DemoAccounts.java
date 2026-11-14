package course.ch11.account;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Готовый код. Демо-пользователи:
 * <ul>
 *   <li>{@code ann} / {@code ann-password} — роль USER;</li>
 *   <li>{@code admin} / {@code admin-password} — роль ADMIN.</li>
 * </ul>
 * Пароли хешируются бином PasswordEncoder. Пока его нет (урок 1, шаг 2), демо-пользователей тоже нет.
 */
@Component
public class DemoAccounts {

    private final AccountStore store;
    private final ObjectProvider<PasswordEncoder> encoder;

    public DemoAccounts(AccountStore store, ObjectProvider<PasswordEncoder> encoder) {
        this.store = store;
        this.encoder = encoder;
    }

    @PostConstruct
    public void reset() {
        store.clear();
        PasswordEncoder passwordEncoder = encoder.getIfAvailable();
        if (passwordEncoder != null) {
            store.save(new Account("ann", passwordEncoder.encode("ann-password"), Role.USER));
            store.save(new Account("admin", passwordEncoder.encode("admin-password"), Role.ADMIN));
        }
    }
}
