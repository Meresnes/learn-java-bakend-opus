package course.ch07.errors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Готовый код. Эндпоинт, который всегда падает с неожиданной ошибкой (урок 4, шаг 4). */
@RestController
public class DebugController {

    @GetMapping("/api/debug/fail")
    public String fail() {
        throw new IllegalStateException("Connection to db://admin:hunter2@10.0.0.5 refused");
    }
}
