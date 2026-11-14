# Урок 3. Роли, права на методах, CORS

Пользователь вошёл. Теперь решаем, что ему можно: правила по адресам, правила на методах сервисов («свои данные видит только владелец») и доступ для фронтенда с другого адреса. В уроке 3 шага.

## Как проходить урок

- Код: [`security/SecurityConfig.java`](../exercises/src/main/java/course/ch11/security/SecurityConfig.java), [`library/BookAdminService.java`](../exercises/src/main/java/course/ch11/library/BookAdminService.java), [`library/LoanQueryService.java`](../exercises/src/main/java/course/ch11/library/LoanQueryService.java).
- Готово: [`AdminController`](../shared/src/main/java/course/ch11/web/AdminController.java) (`GET /api/admin/stats`), [`LibraryController`](../shared/src/main/java/course/ch11/web/LibraryController.java) (`DELETE /api/books/{id}`, `GET /api/users/{username}/loans`).
- Тесты получают токены через вход из урока 2, поэтому сначала должен быть пройден он.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`AuthorizationTest.java`](../exercises/src/test/java/course/ch11/AuthorizationTest.java).

---

## Шаг 1. Роли в правилах адресов

### Теория

Правило может требовать не просто входа, а роли:

```java
.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/reports/**").hasRole("MANAGER")            // право ROLE_MANAGER
        .requestMatchers(HttpMethod.DELETE, "/api/**").hasAnyRole("ADMIN", "MANAGER")
        .anyRequest().authenticated())
```

Порядок важен по-прежнему: правило для `/api/admin/**` должно стоять раньше, чем `anyRequest()`.

Пользователь вошёл, но роли нет — **403**. Не вошёл — **401**. Фронтенд по этим кодам решает разное: 401 — показать вход, 403 — сообщить «недостаточно прав».

### Задание

Добавь в цепочку правило: адреса `/api/admin/**` доступны только пользователям с ролью ADMIN.

Что должно получиться:

| Запрос `GET /api/admin/stats` | Ответ |
|---|---|
| с токеном `admin` | 200, `{"accounts": 2}` |
| с токеном `ann` | 403 |
| без токена | 401 |
| `GET /api/me` с токеном `ann` | по-прежнему 200 |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*AuthorizationTest.step01*"
```

---

## Шаг 2. Права на методах сервисов

### Теория

Правила по адресам не знают о данных. «Выдачи пользователя видит он сам или администратор» по адресу не выразить: адрес `/api/users/{username}/loans` один, а решение зависит от того, чьё имя в нём и кто спрашивает. Такие правила ставят **на методы сервисов**:

```java
@Configuration
@EnableMethodSecurity                 // включить проверку аннотаций на методах
public class SecurityConfig { ... }

@Service
public class OrderService {

    @PreAuthorize("hasRole('MANAGER')")
    public void cancel(long id) { ... }

    @PreAuthorize("#customer == authentication.name or hasRole('MANAGER')")
    public List<Order> ordersOf(String customer) { ... }
}
```

- выражение в `@PreAuthorize` (SpEL) вычисляется **до** вызова метода; `false` — исключение `AccessDeniedException`, ответ 403;
- `#customer` — параметр метода по имени (работает, потому что код компилируется с флагом `-parameters`), `authentication` — текущий пользователь;
- проверка срабатывает при вызове через Spring-бин (прокси, как у `@Transactional`), поэтому вызов изнутри того же класса её обходит.

Права на методах защищают операцию, откуда бы её ни вызвали: из контроллера, из обработчика очереди, из другого сервиса.

### Задание

Добавь правила доступа к методам сервисов:

- удалять книги (`BookAdminService.delete`) может только администратор;
- выдачи пользователя (`LoanQueryService.loansOf`) видит сам этот пользователь или администратор.

Логику методов менять не нужно.

Что должно получиться:

| Запрос | `ann` | `admin` |
|---|---|---|
| `DELETE /api/books/7` | 403 | 204 |
| `GET /api/users/ann/loans` | 200 | 200 |
| `GET /api/users/admin/loans` | 403 | — |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*AuthorizationTest.step02*"
```

---

## Шаг 3. CORS для фронтенда

### Теория

React-приложение в разработке работает на `http://localhost:5173` (Vite), а API — на `http://localhost:8080`. Это **разные источники** (origin: схема, хост, порт). Браузер не даст странице одного источника читать ответы другого, если сервер явно не разрешил. Это правило **CORS**.

Для «непростых» запросов (с заголовком `Authorization`, с JSON, методы `PUT`/`DELETE`) браузер сначала отправляет **предварительный запрос** (preflight):

```
OPTIONS /api/me
Origin: http://localhost:5173
Access-Control-Request-Method: GET
Access-Control-Request-Headers: Authorization
```

и ждёт в ответе разрешения: `Access-Control-Allow-Origin: http://localhost:5173`. Нет разрешения — настоящий запрос не уходит, а в консоли браузера ошибка CORS. Для curl и Postman CORS не существует: это защита именно браузера.

В Spring Security CORS включают в цепочке и описывают правила бином:

```java
http.cors(Customizer.withDefaults());          // взять правила из бина CorsConfigurationSource

@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("https://app.example.com"));
    config.setAllowedMethods(List.of("GET", "POST"));
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", config);
    return source;
}
```

Предварительный запрос не несёт токена, поэтому CORS обрабатывается **до** проверки входа. Именно поэтому его настраивают в Spring Security, а не только в Spring MVC.

`setAllowedOrigins(List.of("*"))` разрешает всем, и с заголовком `Authorization` так делать не стоит: перечисляй адреса своих фронтендов явно.

Альтернатива для разработки — прокси Vite (глава 13): фронтенд обращается к своему же источнику, а Vite пересылает запросы на API. Тогда CORS не нужен, но в продакшене вопрос всё равно встанет, если фронтенд и API на разных адресах.

### Задание

Разреши фронтенду с `http://localhost:5173` обращаться к адресам `/api/**`: методы `GET`, `POST`, `PUT`, `DELETE`, заголовки `Authorization` и `Content-Type`. Другим источникам — нет.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `OPTIONS /api/me`, `Origin: http://localhost:5173`, метод GET, заголовок Authorization | 200, `Access-Control-Allow-Origin: http://localhost:5173` |
| `OPTIONS /api/books/7`, тот же источник, метод DELETE | 200 |
| `OPTIONS /api/me`, `Origin: https://evil.example` | 403 |
| `GET /api/me` с токеном и `Origin: http://localhost:5173` | 200 и тот же заголовок |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*AuthorizationTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch11-security-jwt:test
```

Должно быть `passed 9 / 9`. Сравни с [эталоном](../solutions/src/main/java/course/ch11/security/SecurityConfig.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| роль для адресов | `.requestMatchers("/api/admin/**").hasRole("ADMIN")` |
| права на методах | `@EnableMethodSecurity` + `@PreAuthorize("...")` |
| «владелец или админ» | `@PreAuthorize("#username == authentication.name or hasRole('ADMIN')")` |
| CORS | `http.cors(...)` + бин `CorsConfigurationSource` |
| 401 / 403 | не вошёл / нет прав |

## Почитать глубже (необязательно)

- Spring Security — Method Security: https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html
- Spring Security — CORS: https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html
- MDN — Cross-Origin Resource Sharing: https://developer.mozilla.org/ru/docs/Web/HTTP/CORS
