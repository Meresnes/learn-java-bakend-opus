# Урок 1. Цепочка фильтров, пароли, регистрация

Spring Security встаёт перед контроллерами и решает, пропустить ли запрос. В этом уроке ты настроишь, какие адреса открыты, научишь приложение хранить пароли правильно и напишешь регистрацию. В уроке 3 шага.

## Как проходить урок

- Код: [`security/SecurityConfig.java`](../exercises/src/main/java/course/ch11/security/SecurityConfig.java), [`security/AccountUserDetailsService.java`](../exercises/src/main/java/course/ch11/security/AccountUserDetailsService.java), [`auth/AuthService.java`](../exercises/src/main/java/course/ch11/auth/AuthService.java).
- Готовые классы в [`shared/`](../shared/src/main/java/course/ch11/): хранилище учётных записей `AccountStore` (в памяти), демо-пользователи `DemoAccounts` (`ann` / `ann-password` с ролью USER, `admin` / `admin-password` с ролью ADMIN), контроллеры.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`SecurityBasicsTest.java`](../exercises/src/test/java/course/ch11/SecurityBasicsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон: [`solutions/`](../solutions/src/main/java/course/ch11/).

## Как устроен Spring Security

```
 HTTP-запрос
     │
     ▼
 ┌──────────────────────── SecurityFilterChain ────────────────────────┐
 │  CorsFilter → … → BearerTokenAuthenticationFilter → … → AuthorizationFilter │
 │                   «кто ты?» (аутентификация)          «что тебе можно?»      │
 └────────────────────────────────────────────────────────────────────┘
     │ пропустили
     ▼
 DispatcherServlet → контроллер
```

- **Аутентификация** — кто ты. Фильтр находит в запросе учётные данные (пароль, токен), проверяет их и кладёт результат в `SecurityContext`. Из контекста его потом достаёт контроллер (`Authentication` в параметре метода).
- **Авторизация** — что тебе можно. Последний фильтр сверяет запрос с правилами: открыт ли адрес, есть ли нужная роль.
- **401 Unauthorized** — «не знаю, кто ты»: нет учётных данных или они неверны. **403 Forbidden** — «знаю, кто ты, но нельзя».

Аналогия из фронтенда: цепочка middleware в Express, где каждый `app.use(...)` может ответить сам или передать запрос дальше.

---

## Шаг 1. Цепочка фильтров

### Теория

Правила описывают бином `SecurityFilterChain`. Как только такой бин есть, настройки Spring Boot по умолчанию (всё закрыто, форма входа) отключаются, и действует только то, что описано.

```java
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/catalog/**").permitAll()    // открыто всем
                        .anyRequest().authenticated())                                     // остальное — после входа
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }
}
```

- **Правила проверяются сверху вниз**, срабатывает первое подходящее. Поэтому частные правила пишут раньше общих, а `anyRequest()` — последним.
- **STATELESS** — сервер не создаёт сессию и не ставит cookie `JSESSIONID`. Каждый запрос приносит учётные данные сам (в уроке 2 — токен). Так устроены API для SPA и мобильных клиентов.
- **CSRF** — атака через чужой сайт, который отправляет запрос с cookie жертвы. Защита нужна, когда вход хранится в cookie. Наш API cookie не использует, поэтому защиту отключают.
- **Точка входа** (`authenticationEntryPoint`) решает, что ответить, если пользователь не вошёл, а адрес закрыт. Без неё Spring отвечает 403, а API должен отвечать 401. В уроке 2 эту работу возьмёт на себя проверка JWT.
- **Страница ошибки.** Когда контроллер бросает исключение, Spring Boot перенаправляет запрос на внутренний адрес `/error`. Он тоже проходит через фильтры. Чтобы ответ об ошибке не превращался в 401, такой внутренний переход открывают: `.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`.

### Задание

Открой [`SecurityConfig.java`](../exercises/src/main/java/course/ch11/security/SecurityConfig.java) и опиши цепочку фильтров API:

- `GET /api/public/**` открыт всем;
- `POST /api/auth/register` и `POST /api/auth/login` открыты всем;
- всё остальное — только после входа; если пользователь не вошёл — 401;
- сервер не создаёт сессий, защиты CSRF нет.

Что должно получиться:

| Запрос без входа | Ответ |
|---|---|
| `GET /api/public/hello` | 200, без cookie сессии |
| `GET /api/me`, `GET /api/admin/stats` | 401 |
| `POST /api/auth/register` и `POST /api/auth/login` с пустым телом `{}` | 400: запрос дошёл до проверки полей |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*SecurityBasicsTest.step01*"
```

---

## Шаг 2. Пароли и пользователи

### Теория

**Пароли не хранят.** Хранят **хеш** — результат односторонней функции: из пароля хеш получить легко, обратно — нельзя. При входе хешируют введённый пароль и сравнивают.

Для паролей нужен **медленный** хеш с **солью**: **BCrypt**, Argon2. Медленный — чтобы перебор миллиардов вариантов стал невыгодным. Соль — случайная добавка, своя у каждого хеша: два одинаковых пароля дают разные хеши, и заранее составленные таблицы бесполезны. SHA-256 и тем более MD5 для паролей не годятся: они быстрые.

```java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

String hash = encoder.encode("secret");          // $2a$10$Xk3...  — алгоритм, сложность, соль и хеш в одной строке
boolean ok = encoder.matches("secret", hash);    // true
```

Как Spring Security узнаёт о пользователях? Через интерфейс `UserDetailsService` с одним методом: найти пользователя по имени. Ты реализуешь его поверх своего хранилища, а Spring сам сравнит пароль и возьмёт права.

```java
@Service
public class MemberDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) {
        Member member = members.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
        return User.withUsername(member.email())
                .password(member.passwordHash())     // хеш, а не пароль
                .roles("USER")                       // станет правом ROLE_USER
                .build();
    }
}
```

**Роль и право.** В Spring Security у пользователя есть набор прав (`GrantedAuthority`) — строк. Роль — право с префиксом `ROLE_`: `.roles("ADMIN")` даёт право `ROLE_ADMIN`, а проверка `hasRole("ADMIN")` ищет именно его.

Демо-пользователи (`DemoAccounts`) появятся, как только в контейнере будет бин `PasswordEncoder`: им хешируются их пароли.

### Задание

1. В `SecurityConfig` объяви, как приложение хеширует пароли: BCrypt.
2. Сделай [`AccountUserDetailsService`](../exercises/src/main/java/course/ch11/security/AccountUserDetailsService.java) бином, через который Spring Security находит пользователя по имени в `AccountStore`: с хешем пароля из хранилища и правом, соответствующим роли учётной записи. Неизвестное имя — `UsernameNotFoundException`.

Что должно получиться:

| Проверка | Результат |
|---|---|
| хеш пароля `ann` в `AccountStore` | начинается с `$2`, подходит к `ann-password` |
| два хеша одного пароля | разные |
| пользователь `admin` | хеш из хранилища, право `ROLE_ADMIN` |
| пользователь `ann` | право `ROLE_USER` |
| пользователь `nobody` | `UsernameNotFoundException` |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*SecurityBasicsTest.step02*"
```

---

## Шаг 3. Регистрация

### Теория

Регистрация — обычная бизнес-операция: проверить, что имя свободно, сохранить учётную запись с хешем пароля, вернуть результат **без** хеша. Контроллер [`AuthController`](../shared/src/main/java/course/ch11/auth/AuthController.java) и проверка полей (`RegisterRequest`) уже готовы, обработчик `ApiErrors` превращает `ConflictException` в 409.

Новый пользователь всегда получает обычную роль. Роль из запроса не берут: иначе любой зарегистрируется администратором.

### Задание

Реализуй метод `register` в [`AuthService`](../exercises/src/main/java/course/ch11/auth/AuthService.java):

- имя занято — `ConflictException`, в сообщении есть имя; существующая учётная запись не меняется;
- иначе сохраняется новая учётная запись с ролью USER и хешем пароля;
- метод возвращает имя и роль.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `POST /api/auth/register {"username": "bob", "password": "bob-password-1"}` | 201, `{"username": "bob", "role": "USER"}`, ни пароля, ни хеша в ответе |
| в `AccountStore` | `bob` с хешем BCrypt |
| то же с именем `ann` | 409, в `detail` есть `ann`; пароль `ann` прежний |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*SecurityBasicsTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch11-security-jwt:test --tests "*SecurityBasicsTest"
```

Должно быть 3 зелёных шага урока 1. Сравни с [эталоном](../solutions/src/main/java/course/ch11/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| правила доступа | бин `SecurityFilterChain`, `authorizeHttpRequests(...)` |
| открыть адрес | `.requestMatchers(...).permitAll()` |
| закрыть остальное | `.anyRequest().authenticated()` (последним) |
| без сессий | `sessionCreationPolicy(STATELESS)` |
| хеш пароля | `PasswordEncoder` → `BCryptPasswordEncoder` |
| откуда брать пользователей | бин `UserDetailsService` |
| 401 и 403 | «кто ты?» и «тебе нельзя» |

## Почитать глубже (необязательно)

- Spring Security — Architecture: https://docs.spring.io/spring-security/reference/servlet/architecture.html
- Spring Security — Password Storage: https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html
- OWASP — Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
