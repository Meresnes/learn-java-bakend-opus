# Шпаргалка · Глава 07

## Приложение

```java
@SpringBootApplication
@ConfigurationPropertiesScan
public class LibraryApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibraryApplication.class, args);
    }
}
```

```bash
./gradlew :ch07-spring-boot-rest:bootRun          # http://localhost:8080
```

## Настройки

```yaml
# application.yml
server:
  port: 8080
library:
  name: City Library
  loan-days: 21
```

```java
@ConfigurationProperties(prefix = "library")
public record LibraryProperties(String name, int loanDays) { }
```

## Контроллер

```java
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookStore store;
    public BookController(BookStore store) { this.store = store; }

    @GetMapping
    public List<Book> list(@RequestParam(required = false) String author) { ... }

    @GetMapping("/{id}")
    public ResponseEntity<Book> get(@PathVariable long id) {
        return store.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Book> create(@Valid @RequestBody BookRequest request) {
        Book created = store.create(request);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    @PutMapping("/{id}")    public ResponseEntity<Book> update(@PathVariable long id, @RequestBody BookRequest r) { ... }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) { ... }
}
```

## Соглашения REST

| Действие | Запрос | Ответ |
|---|---|---|
| список | `GET /api/books` | 200 |
| один | `GET /api/books/{id}` | 200 / 404 |
| создать | `POST /api/books` | 201 + `Location` |
| заменить | `PUT /api/books/{id}` | 200 / 404 |
| удалить | `DELETE /api/books/{id}` | 204 / 404 |

## DTO и проверка

```java
public record RegisterMemberRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 64) String password) { }

public record MemberResponse(Long id, String name, String email) {
    public static MemberResponse from(Member m) { return new MemberResponse(m.id(), m.name(), m.email()); }
}
```

## Ошибки

```java
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        problem.setProperty("errors", /* поле → текст */ errors);
        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail unexpected(Exception e) {
        log.error("Unexpected error", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }
}
```

## Полезные адреса запущенного приложения

| Адрес | Что там |
|---|---|
| `/swagger-ui/index.html` | документация API и отправка запросов |
| `/v3/api-docs` | описание API в формате OpenAPI (из него генерируют TypeScript-клиент, глава 13) |

## Ловушки

| Ловушка | Правильно |
|---|---|
| главный класс не в корневом пакете | бины не найдутся |
| глагол в адресе (`/getBooks`) | метод HTTP + существительное |
| внутренняя модель в ответе | DTO |
| `@NotBlank` без `@Valid` | проверка не выполнится |
| `@Size` / `@Email` для обязательного поля | добавить `@NotBlank` / `@NotNull` |
| `try/catch` в каждом контроллере | `@RestControllerAdvice` |
| текст исключения в ответе 500 | нейтральное сообщение + лог |
| свой `@ExceptionHandler` для `MethodArgumentNotValidException` при наследовании `ResponseEntityExceptionHandler` | переопределить `handleMethodArgumentNotValid` |
