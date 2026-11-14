package course.ch11.library;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Выдачи пользователя. Логика готова, не хватает только правила доступа.
 *
 * УРОК 3, ШАГ 2. Теория и задание: chapters/11-security-jwt/theory/03-authorization.md
 */
@Service
public class LoanQueryService {

    // ════════════════════════════════════════════════════════════════
    // УРОК 3, ШАГ 2. Выдачи пользователя видит он сам или администратор.
    // ════════════════════════════════════════════════════════════════
    public List<String> loansOf(String username) {
        return List.of(username + ": Dune, due 2026-03-15");
    }
}
