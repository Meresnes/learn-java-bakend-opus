package course.ch11.account;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Готовый код. Хранилище учётных записей в памяти (в итоговом проекте их место — таблица users). */
@Component
public class AccountStore {

    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    public Optional<Account> findByUsername(String username) {
        return Optional.ofNullable(accounts.get(username));
    }

    public boolean exists(String username) {
        return accounts.containsKey(username);
    }

    public Account save(Account account) {
        accounts.put(account.username(), account);
        return account;
    }

    public int count() {
        return accounts.size();
    }

    public void clear() {
        accounts.clear();
    }
}
