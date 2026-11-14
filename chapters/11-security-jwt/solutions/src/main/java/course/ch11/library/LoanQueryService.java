package course.ch11.library;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

/** Выдачи пользователя (эталон). */
@Service
public class LoanQueryService {

    // Урок 3, шаг 2
    @PreAuthorize("#username == authentication.name or hasRole('ADMIN')")
    public List<String> loansOf(String username) {
        return List.of(username + ": Dune, due 2026-03-15");
    }
}
