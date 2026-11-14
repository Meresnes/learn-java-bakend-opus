package hub.loan;

import hub.loan.LoanDtos.BorrowRequest;
import hub.loan.LoanDtos.LoanResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> borrow(@Valid @RequestBody BorrowRequest request, Authentication auth) {
        LoanResponse loan = service.borrow(auth.getName(), request.bookId());
        return ResponseEntity.created(URI.create("/api/loans/" + loan.id())).body(loan);
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnBook(@PathVariable long id, Authentication auth) {
        return service.returnBook(auth.getName(), id);
    }

    @GetMapping("/my")
    public List<LoanResponse> my(Authentication auth) {
        return service.my(auth.getName());
    }
}
