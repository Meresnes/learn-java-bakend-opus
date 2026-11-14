package course.ch11.web;

import course.ch11.account.AccountStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Готовый код. Адреса администратора. Кто их может вызывать, решают правила безопасности. */
@RestController
public class AdminController {

    private final AccountStore accounts;

    public AdminController(AccountStore accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/api/admin/stats")
    public Map<String, Integer> stats() {
        return Map.of("accounts", accounts.count());
    }
}
