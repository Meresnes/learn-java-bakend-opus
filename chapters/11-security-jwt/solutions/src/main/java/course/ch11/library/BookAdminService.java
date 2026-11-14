package course.ch11.library;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Управление книгами (эталон). */
@Service
public class BookAdminService {

    private final Set<Long> deleted = ConcurrentHashMap.newKeySet();

    // Урок 3, шаг 2
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        deleted.add(id);
    }
}
