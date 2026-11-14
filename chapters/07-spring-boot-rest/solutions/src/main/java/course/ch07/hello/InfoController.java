package course.ch07.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Информация о библиотеке.
 */
@RestController
public class InfoController {

    private final LibraryProperties properties;

    public InfoController(LibraryProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/api/info")
    public LibraryProperties info() {
        return properties;
    }
}
