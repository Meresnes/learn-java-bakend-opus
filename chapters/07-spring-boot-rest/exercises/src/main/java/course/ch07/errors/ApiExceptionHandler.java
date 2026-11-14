package course.ch07.errors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * УРОК 4. Единая обработка ошибок для всех контроллеров.
 *
 * Теория и задания: chapters/07-spring-boot-rest/theory/04-error-handling.md
 * Проверка шага:    ./gradlew :ch07-spring-boot-rest:test --tests "*ErrorHandlingTest.step01*"
 *
 * Класс уже наследует ResponseEntityExceptionHandler — готовую обработку стандартных ошибок Spring.
 * Методы для своих ошибок добавляешь сам.
 */
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    // ════════════════════════════════════════════════════════════════
    // ШАГИ 1, 2 и 4. Обработчики своих ошибок.
    // ════════════════════════════════════════════════════════════════
    // твой код здесь ↓


    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. Ошибки проверки данных запроса.
    //   Метод переопределяет готовый метод родителя. Сейчас он просто вызывает родителя.
    // ════════════════════════════════════════════════════════════════
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        // твой код здесь ↓
        return super.handleMethodArgumentNotValid(ex, headers, status, request);
    }
}
