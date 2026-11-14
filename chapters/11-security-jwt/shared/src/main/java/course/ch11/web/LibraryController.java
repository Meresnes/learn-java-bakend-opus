package course.ch11.web;

import course.ch11.library.BookAdminService;
import course.ch11.library.LoanQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Готовый код. Контроллер ничего не знает о правах: их проверяют аннотации на методах сервисов
 * (урок 3, шаг 2).
 */
@RestController
public class LibraryController {

    private final BookAdminService books;
    private final LoanQueryService loans;

    public LibraryController(BookAdminService books, LoanQueryService loans) {
        this.books = books;
        this.loans = loans;
    }

    @DeleteMapping("/api/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable long id) {
        books.delete(id);
    }

    @GetMapping("/api/users/{username}/loans")
    public List<String> loans(@PathVariable String username) {
        return loans.loansOf(username);
    }
}
