package course.ch11.library;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Управление книгами. Логика готова, не хватает только правила доступа.
 *
 * УРОК 3, ШАГ 2. Теория и задание: chapters/11-security-jwt/theory/03-authorization.md
 */
@Service
public class BookAdminService {

    private final Set<Long> deleted = ConcurrentHashMap.newKeySet();

    // ════════════════════════════════════════════════════════════════
    // УРОК 3, ШАГ 2. Удалять книги может только администратор.
    // ════════════════════════════════════════════════════════════════
    public void delete(long id) {
        deleted.add(id);
    }
}
