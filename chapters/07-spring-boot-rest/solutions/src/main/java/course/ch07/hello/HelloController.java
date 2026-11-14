package course.ch07.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** ЭТАЛОН к уроку 1, шаги 2–3. */
@RestController
@RequestMapping("/api/hello")
public class HelloController {

    // ШАГ 2
    @GetMapping
    public String hello() {
        return "Hello, Library!";
    }

    // ШАГ 3
    @GetMapping("/{name}")
    public String helloName(@PathVariable String name,
                            @RequestParam(defaultValue = "en") String lang) {
        String greeting = lang.equals("ru") ? "Привет" : "Hello";
        return greeting + ", " + name + "!";
    }
}
