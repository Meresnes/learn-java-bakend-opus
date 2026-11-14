package project03.reference;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Справочники для выпадающих списков на фронтенде. */
@RestController
@RequestMapping("/api")
public class ReferenceController {

    private final ReferenceService service;

    public ReferenceController(ReferenceService service) {
        this.service = service;
    }

    @GetMapping("/brands")
    public List<BrandResponse> brands() {
        return service.brands();
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return service.categories();
    }
}
