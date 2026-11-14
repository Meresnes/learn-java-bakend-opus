# Урок 1. Контракт API для фронтенда

Ты фронтендер и знаешь, как неудобно работать с API, где поле «иногда приходит, иногда нет», ошибки каждый раз в новом формате, а документация отстаёт от кода. В этом уроке ты по другую сторону: делаешь API, с которым фронтенду легко. В уроке 3 шага: точный контракт OpenAPI, одинаковые ошибки 401 и 403, CORS для заголовков.

## Как проходить урок

- Код: [`books/`](../exercises/src/main/java/course/ch13/books/) (контроллер и DTO), [`auth/AuthController.java`](../exercises/src/main/java/course/ch13/auth/AuthController.java), [`config/`](../exercises/src/main/java/course/ch13/config/). Логика везде готова, ты описываешь контракт и настраиваешь безопасность.
- Готово в [`shared/`](../shared/src/main/java/course/ch13/): книги в памяти (20 штук), пользователи `ann` / `ann-password` (USER) и `admin` / `admin-password` (ADMIN), JWT из главы 11, обработчик ошибок.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ApiContractTest.java`](../exercises/src/test/java/course/ch13/ApiContractTest.java).
- Эталон: [`solutions/src/main/java/course/ch13/`](../solutions/src/main/java/course/ch13/).

---

## Шаг 1. Контракт OpenAPI

### Теория

**OpenAPI** — машиночитаемое описание API: адреса, параметры, схемы запросов и ответов, коды ошибок, способ авторизации. springdoc (глава 07) строит его по коду и отдаёт на `/v3/api-docs`, а Swagger UI показывает его на `/swagger-ui.html`.

Из этого описания фронтенд генерирует типы TypeScript (урок 2). Поэтому неточности контракта превращаются в неудобные типы:

| В контракте | В TypeScript |
|---|---|
| поле не помечено обязательным | `title?: string` — проверка на `undefined` при каждом использовании |
| у операции нет `operationId` | имя по названию метода Java: `get`, `list`, `get_1`... |
| ответ 404 не описан | фронтенд не знает, что ошибка придёт в виде ProblemDetail |

Что настраивают аннотациями:

```java
@Tag(name = "orders")                                      // группа в Swagger UI
public class OrderController {

    @GetMapping("/{id}")
    @Operation(operationId = "getOrder", summary = "Заказ по id")
    @ApiResponse(responseCode = "200", description = "Заказ")
    @ApiResponse(responseCode = "404", description = "Нет заказа",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public OrderResponse get(@PathVariable long id) { ... }
}

public record OrderResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "42") long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String status,
        String comment) {                                   // необязательное: может быть null
}
```

- для **запросов** springdoc сам переносит `@NotNull` и `@NotBlank` в список обязательных полей;
- для **ответов** аннотаций проверки нет, и обязательность указывают через `@Schema(requiredMode = REQUIRED)`;
- описывать стоит только ответы, о которых фронтенду нужно знать: успешный и ожидаемые ошибки.

**Способ авторизации** описывают один раз на всё API: схему безопасности и требование «по умолчанию нужен токен».

```java
@Configuration
@OpenAPIDefinition(info = @Info(title = "Shop API", version = "1.0"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig { }
```

Публичные операции освобождают от общего требования аннотацией `@SecurityRequirements` без параметров: пустой список требований. В Swagger UI появится кнопка **Authorize**, куда вставляют токен.

### Задание

Опиши контракт API так, чтобы из него получались точные типы.

- Имена операций: `listBooks` (`GET /api/books`), `getBook` (`GET /api/books/{id}`), `createBook` (`POST /api/books`), `login` (`POST /api/auth/login`). Имена методов Java не меняй.
- Все поля `BookResponse` и `PageResponse` обязательны.
- У `getBook` описан ответ 404: `ProblemDetail` в `application/problem+json`.
- API защищено токеном Bearer в формате JWT, схема называется `bearerAuth` и требуется по умолчанию. Для `login` токен не требуется.

Что должно получиться (тест читает `/v3/api-docs`):

| Проверка | Результат |
|---|---|
| `operationId` четырёх операций | `listBooks`, `getBook`, `createBook`, `login` |
| `required` у `BookResponse` | `id`, `title`, `author`, `year`, `available` |
| `required` у `PageResponseBookResponse` | `items`, `page`, `size`, `totalElements`, `totalPages` |
| `required` у `CreateBookRequest` | `title`, `author`, `year` (это уже работает) |
| ответ 404 у `getBook` | ссылка на схему `ProblemDetail` в `application/problem+json` |
| `components.securitySchemes.bearerAuth` | `http`, `bearer`, `JWT`; общее требование `bearerAuth` |
| `security` у `login` | пустой список |

### Проверка

```bash
./gradlew :ch13-react-integration:test --tests "*ApiContractTest.step01*"
```

Посмотри результат глазами: `./gradlew :ch13-react-integration:bootRun` и http://localhost:8080/swagger-ui.html. Нажми Authorize, вставь токен из `login` и вызови `listBooks`.

---

## Шаг 2. Ошибки 401 и 403 в общем формате

### Теория

Ошибки контроллеров уже приходят как ProblemDetail (глава 07). Но 401 и 403 рождаются **раньше** контроллеров — в фильтрах Spring Security, и `@RestControllerAdvice` их не видит. По умолчанию resource server отвечает на них пустым телом и заголовком `WWW-Authenticate`. Для фронтенда это значит: ветка «разобрать ошибку» должна уметь ещё и пустое тело.

В цепочке фильтров есть два места для таких ответов:

- **точка входа** (`AuthenticationEntryPoint`) — пользователь не вошёл или токен плохой: 401;
- **обработчик отказа** (`AccessDeniedHandler`) — вошёл, но прав нет: 403.

Оба — функциональные интерфейсы, и их удобно задать лямбдой, которая сама пишет ответ:

```java
AuthenticationEntryPoint entryPoint = (request, response, exception) -> {
    response.setStatus(401);
    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
    objectMapper.writeValue(response.getOutputStream(),
            ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication required"));
};

http.exceptionHandling(e -> e.authenticationEntryPoint(entryPoint).accessDeniedHandler(...));
```

`ObjectMapper` Spring Boot внедряется в класс настроек через конструктор, как любой бин.

Ловушка: у resource server есть **своя** точка входа для запросов с плохим токеном. Её задают внутри `oauth2ResourceServer(oauth -> oauth.authenticationEntryPoint(...))`. Если настроить только `exceptionHandling`, запрос без токена получит ProblemDetail, а запрос с испорченным токеном — снова пустой ответ.

### Задание

Сделай так, чтобы ответы 401 и 403 приходили в формате ProblemDetail (`application/problem+json`) с кодом в `status`, стандартным названием в `title` и пояснением в `detail`: и без токена, и с испорченным токеном, и при нехватке прав.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/books` без токена | 401, `application/problem+json`, `title` = Unauthorized, `detail` не пустой |
| `GET /api/books` с `Bearer broken.token.value` | 401, ProblemDetail |
| `POST /api/books` от `ann` | 403, ProblemDetail, `title` = Forbidden |
| `GET /api/books/999` от `ann` | по-прежнему 404 ProblemDetail |

### Проверка

```bash
./gradlew :ch13-react-integration:test --tests "*ApiContractTest.step02*"
```

---

## Шаг 3. CORS: заголовки ответа и кеш проверки

### Теория

CORS разобран в главе 11. Две детали, о которых обычно вспоминают уже на фронтенде.

**Заголовки ответа видны скрипту не все.** Браузер даёт JavaScript прочитать из ответа другого источника только «простые» заголовки (`Content-Type` и ещё несколько). `response.headers.get('Location')` вернёт `null`, хотя во вкладке Network заголовок виден. Чтобы скрипт его увидел, сервер перечисляет такие заголовки в `Access-Control-Expose-Headers`:

```java
config.setExposedHeaders(List.of("Location", "X-Total-Count"));
```

**Предварительный запрос — лишний запрос.** Перед каждым «непростым» запросом браузер отправляет `OPTIONS`. Ответ на него можно кешировать: заголовок `Access-Control-Max-Age` говорит браузеру, сколько секунд не спрашивать снова.

```java
config.setMaxAge(3600L);
```

Если фронтенд и API отдаются с одного адреса (прокси Vite в разработке, общий домен или nginx в продакшене), CORS не нужен вовсе. Об этом — в уроке 2.

### Задание

Разреши фронтенду `http://localhost:5173` обращаться к `/api/**` (методы `GET`, `POST`, `PUT`, `DELETE`, заголовки `Authorization` и `Content-Type`). Скрипт фронтенда должен видеть заголовок `Location`, а браузер — помнить результат предварительной проверки час. Другим источникам — нет.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `OPTIONS /api/books`, `Origin: http://localhost:5173`, метод POST, заголовки Authorization и Content-Type | 200, `Access-Control-Allow-Origin: http://localhost:5173`, `Access-Control-Max-Age: 3600` |
| `OPTIONS` с `Origin: https://evil.example` | 403 |
| `POST /api/books` от `admin` с `Origin: http://localhost:5173` | 201, `Access-Control-Expose-Headers` содержит `Location` |

### Проверка

```bash
./gradlew :ch13-react-integration:test --tests "*ApiContractTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch13-react-integration:test
```

Должно быть `passed 3 / 3`. Теперь сохрани контракт для фронтенда — он понадобится в уроке 2:

```bash
./gradlew :ch13-react-integration:exportOpenApi
```

Команда запустит приложение, скачает `/v3/api-docs` и сохранит в `chapters/13-react-integration/frontend/openapi.json`.

Сравни с [эталоном](../solutions/src/main/java/course/ch13/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| имя операции | `@Operation(operationId = "...")` |
| обязательное поле ответа | `@Schema(requiredMode = REQUIRED)` |
| описать ошибку | `@ApiResponse(responseCode = "404", content = @Content(...))` |
| JWT в контракте | `@SecurityScheme(type = HTTP, scheme = "bearer", bearerFormat = "JWT")` + `@OpenAPIDefinition(security = ...)` |
| публичная операция | `@SecurityRequirements` без параметров |
| 401 / 403 в своём формате | `authenticationEntryPoint`, `accessDeniedHandler`; для плохого токена — внутри `oauth2ResourceServer` |
| заголовок виден скрипту | `setExposedHeaders(...)` |
| кеш предварительного запроса | `setMaxAge(...)` |

## Почитать глубже (необязательно)

- springdoc-openapi — FAQ: https://springdoc.org/faq.html
- OpenAPI Specification: https://spec.openapis.org/oas/v3.1.0
- MDN — Access-Control-Expose-Headers: https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Access-Control-Expose-Headers
