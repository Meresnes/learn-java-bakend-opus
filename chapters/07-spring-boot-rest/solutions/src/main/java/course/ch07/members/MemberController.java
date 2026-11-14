package course.ch07.members;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/** ЭТАЛОН к уроку 3, шаги 1–2. */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberStore store;

    public MemberController(MemberStore store) {
        this.store = store;
    }

    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable long id) {
        return MemberResponse.from(store.getById(id));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> register(@Valid @RequestBody RegisterMemberRequest request) {
        Member member = store.register(request.name(), request.email(), request.password());
        return ResponseEntity.created(URI.create("/api/members/" + member.id()))
                .body(MemberResponse.from(member));
    }
}
