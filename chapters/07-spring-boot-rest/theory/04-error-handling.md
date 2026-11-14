# Урок 4. Обработка ошибок

Для фронтенда ошибки API так же важны, как успешные ответы: по ним показывают «читатель не найден», подсвечивают неправильное поле формы, предлагают войти с другим e-mail. Значит, каждая ошибка должна приходить с правильным статусом и в одном и том же формате. В уроке 4 шага.

## Как проходить урок

- Код пишется в [`ApiExceptionHandler.java`](../exercises/src/main/java/course/ch07/errors/ApiExceptionHandler.java).
- Готовые классы в [`shared/.../errors/`](../shared/src/main/java/course/ch07/errors/): исключения `NotFoundException` и `ConflictException`, их бросает `MemberStore`, и `DebugController` с эндпоинтом `GET /api/debug/fail`, который всегда падает.
- Урок опирается на контроллер читателей из урока 3.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ErrorHandlingTest.java`](../exercises/src/test/java/course/ch07/ErrorHandlingTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай: [`solutions/.../ApiExceptionHandler.java`](../solutions/src/main/java/course/ch07/errors/ApiExceptionHandler.java).

## Проблема

Сейчас запрос несуществующего читателя приводит к тому, что `MemberStore` бросает `NotFoundException`, оно вылетает из контроллера, и клиент получает `500 Internal Server Error`. Это неправда: сервер в порядке, просто читателя нет. Правильный ответ — `404`.

Можно ловить исключение в каждом методе каждого контроллера. Но тогда обработка ошибок размажется по всему коду и где-нибудь обязательно окажется разной.

## Решение: один обработчик на всё приложение

Класс с аннотацией `@RestControllerAdvice` перехватывает исключения, вылетевшие из **любого** контроллера. В нём пишут методы, помеченные `@ExceptionHandler`: каждый отвечает за свой тип исключения и решает, каким будет ответ.

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(PaymentDeclinedException.class)
    public ProblemDetail handlePaymentDeclined(PaymentDeclinedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.PAYMENT_REQUIRED, e.getMessage());
    }
}
```

Это то же, что error-middleware в Express: `app.use((err, req, res, next) => ...)`.

Если для исключения подходят несколько обработчиков, Spring выбирает самый точный по типу.

## Формат ошибки: ProblemDetail

Для тела ошибки есть стандарт **RFC 9457 (Problem Details for HTTP APIs)**, и Spring его поддерживает классом `ProblemDetail`:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Member 99 not found",
  "instance": "/api/members/99"
}
```

- `ProblemDetail.forStatusAndDetail(статус, текст)` создаёт объект; `title` Spring подставит по статусу сам, `instance` — адрес запроса.
- Ответ уходит с типом содержимого `application/problem+json`.
- Свои поля добавляются методом `problem.setProperty("имя", значение)`.

Фронтенд получает один формат для любой ошибки и может обрабатывать их одним кодом.

## Готовая основа

Класс-заготовка уже наследует `ResponseEntityExceptionHandler`. Это готовый обработчик Spring для **его собственных** ошибок: неверный JSON в теле, неподдерживаемый метод, неизвестный адрес, ошибки проверки данных. Он превращает их в `ProblemDetail` с правильным статусом. Твоя задача — добавить обработку своих ошибок рядом.

---

## Шаг 1. 404 для ненайденного объекта

### Теория

Вся теория выше. Обрати внимание: класс-заготовка пока не помечен никакой аннотацией, поэтому Spring о нём не знает.

### Задание

Подключи обработчик ошибок ко всем контроллерам приложения. Когда где-то в приложении возникает `NotFoundException`, клиент должен получать ответ `404` в формате `ProblemDetail`, где в поле `detail` — сообщение исключения.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/members/99` | `404`, `application/problem+json`, `"title": "Not Found"`, `"detail": "Member 99 not found"` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*ErrorHandlingTest.step01*"
```

---

## Шаг 2. 409 для конфликта

### Теория

Статусы ошибок клиента, которые встречаются чаще всего:

| Статус | Когда |
|---|---|
| `400 Bad Request` | данные запроса неправильные |
| `401 Unauthorized` | клиент не представился (глава 11) |
| `403 Forbidden` | клиент известен, но прав нет (глава 11) |
| `404 Not Found` | такого объекта нет |
| `409 Conflict` | запрос противоречит текущему состоянию: e-mail занят, книга уже выдана |
| `422 Unprocessable Content` | данные формально верные, но нарушают бизнес-правило (используют не все) |

Статусы `5xx` означают, что ошибся **сервер**. Клиенту их ошибки исправить нельзя.

### Задание

Когда возникает `ConflictException`, клиент должен получать ответ `409` в формате `ProblemDetail` с сообщением исключения в поле `detail`.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| регистрация с e-mail `ANN@mail.com` (Ann уже есть) | `409`, `application/problem+json`, `detail` содержит `ANN@mail.com` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*ErrorHandlingTest.step02*"
```

---

## Шаг 3. Понятные ошибки проверки

### Теория

Когда данные не прошли проверку (урок 3, шаг 3), Spring бросает `MethodArgumentNotValidException`, и родительский класс отвечает `400`. Но в его ответе не видно, **какие** поля неправильные, а фронтенду нужно подсветить именно их.

Эту ошибку обрабатывает не отдельный `@ExceptionHandler`, а метод родителя `handleMethodArgumentNotValid`. В заготовке он уже переопределён и пока просто вызывает родителя. Свой обработчик через `@ExceptionHandler(MethodArgumentNotValidException.class)` писать нельзя: Spring найдёт два обработчика одной ошибки и не запустится.

Ошибки по полям достаются из исключения так:

```java
for (FieldError error : ex.getBindingResult().getFieldErrors()) {
    error.getField();           // имя поля: "email"
    error.getDefaultMessage();  // текст ошибки: "must be a well-formed email address"
}
```

У одного поля может быть несколько ошибок сразу (например, `@NotBlank` и `@Email` для пустой строки).

Текст ошибок зависит от языка системы: на русской Windows он будет по-русски. Свой текст задают в аннотации: `@NotBlank(message = "name is required")`.

Ответ метода — `ResponseEntity<Object>`. В него можно положить `ProblemDetail` как тело: `ResponseEntity.badRequest().body(problem)`.

### Задание

Ответ `400` на неправильные данные должен сообщать, что именно не так. Помимо стандартных полей `ProblemDetail`, в нём должно быть поле `errors`: объект, где ключ — имя неправильного поля запроса, а значение — текст ошибки. Если у поля несколько ошибок, достаточно одной. Поля без ошибок в `errors` не попадают.

Что должно получиться:

| Тело запроса | `errors` в ответе `400` |
|---|---|
| `{"name": "", "email": "not-an-email", "password": "short"}` | ключи `name`, `email`, `password` |
| `{"name": "Bob", "email": "bob@mail.com", "password": "short"}` | только ключ `password` |

Пример ответа:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": {
    "email": "must be a well-formed email address",
    "password": "size must be between 8 and 64"
  }
}
```

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*ErrorHandlingTest.step03*"
```

---

## Шаг 4. Неожиданные ошибки

### Теория

Кроме ожидаемых ошибок, бывают и неожиданные: упала база, в коде `NullPointerException`. Их тоже нужно поймать и превратить в ответ `500` в том же формате.

Главное правило: **текст неожиданной ошибки клиенту не показывают**. В сообщениях исключений бывают адреса серверов, имена таблиц, фрагменты SQL, а иногда и пароли. Злоумышленник по ним изучает устройство системы. Клиент получает нейтральное «Internal server error», а подробности со стеком вызовов пишутся в лог, где их увидят разработчики:

```java
private static final Logger log = LoggerFactory.getLogger(MyHandler.class);
...
log.error("Unexpected error", e);      // исключение — последним аргументом, чтобы в лог попал стек
```

Обработчик для `Exception` подходит для любого исключения. Но Spring выбирает **самый точный** обработчик, поэтому `NotFoundException` по-прежнему попадёт в свой метод, а стандартные ошибки Spring — в методы родителя.

### Задание

Любая ошибка, для которой нет своего обработчика, должна превращаться в ответ `500` в формате `ProblemDetail`. Подробности ошибки в ответ попадать не должны, но должны попадать в лог приложения.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/debug/fail` | `500`, `application/problem+json`; в теле нет ни `hunter2`, ни `db://` из сообщения исключения |
| `GET /api/members/99` (шаг 1) | по-прежнему `404` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*ErrorHandlingTest.step04*"
```

---

## Урок пройден

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*ErrorHandlingTest"
```

Должно быть `passed 4 / 4`. Сравни с [эталоном](../solutions/src/main/java/course/ch07/errors/ApiExceptionHandler.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

После этого глава 07 пройдена целиком. Проверь всё разом: `./gradlew :ch07-spring-boot-rest:test` должно показать `passed 16 / 16`.

## Что запомнить

| Задача | Как |
|---|---|
| обработчик для всех контроллеров | `@RestControllerAdvice` |
| обработать тип исключения | метод с `@ExceptionHandler(Тип.class)` |
| формат ошибки | `ProblemDetail.forStatusAndDetail(статус, текст)` |
| своё поле в ошибке | `problem.setProperty("errors", map)` |
| стандартные ошибки Spring | наследовать `ResponseEntityExceptionHandler` |
| ошибки проверки | переопределить `handleMethodArgumentNotValid` |
| неожиданная ошибка | `500` без подробностей + `log.error(..., e)` |

| Статус | Ошибка |
|---|---|
| 400 | неправильные данные |
| 404 | объекта нет |
| 409 | конфликт с текущим состоянием |
| 500 | ошибка сервера |

## Почитать глубже (необязательно)

- Spring Framework Reference — Error Responses: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
- RFC 9457 — Problem Details for HTTP APIs: https://www.rfc-editor.org/rfc/rfc9457
- Baeldung — Error Handling for REST with Spring: https://www.baeldung.com/exception-handling-for-rest-with-spring
