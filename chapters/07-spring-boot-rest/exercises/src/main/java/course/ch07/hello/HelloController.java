package course.ch07.hello;

/**
 * УРОК 1, ШАГИ 2–3. Первый контроллер.
 *
 * Теория и задания: chapters/07-spring-boot-rest/theory/01-spring-boot.md
 * Проверка шага:    ./gradlew :ch07-spring-boot-rest:test --tests "*SpringBootBasicsTest.step02*"
 *
 * Аннотации к классу и методам добавляешь сам. Сигнатуры методов можно менять.
 */
public class HelloController {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. hello — приветствие от библиотеки.
    // ════════════════════════════════════════════════════════════════
    public String hello() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. helloName — приветствие по имени на выбранном языке.
    // ════════════════════════════════════════════════════════════════
    public String helloName(String name, String lang) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }
}
