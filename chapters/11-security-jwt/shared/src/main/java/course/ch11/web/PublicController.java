package course.ch11.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Готовый код. Открытые адреса: доступны без входа. */
@RestController
public class PublicController {

    @GetMapping("/api/public/hello")
    public Map<String, String> hello() {
        return Map.of("message", "Hello from the library");
    }
}
