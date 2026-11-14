# Урок 2. JWT: выдача, вход, проверка

После входа клиент должен как-то доказывать в каждом запросе, кто он. Отправлять пароль каждый раз плохо, хранить сессию на сервере — неудобно для API. Стандартное решение — **токен**: сервер один раз проверяет пароль и выдаёт подписанную справку «это ann, роль USER, до 15:00». В уроке 3 шага: выдать токен, сделать вход, научить API принимать токен.

## Как проходить урок

- Код: [`security/JwtConfig.java`](../exercises/src/main/java/course/ch11/security/JwtConfig.java), [`auth/TokenService.java`](../exercises/src/main/java/course/ch11/auth/TokenService.java), метод `login` в [`auth/AuthService.java`](../exercises/src/main/java/course/ch11/auth/AuthService.java), [`security/SecurityConfig.java`](../exercises/src/main/java/course/ch11/security/SecurityConfig.java).
- Готово: настройки `app.jwt.secret` и `app.jwt.ttl` в [`application.yml`](../shared/src/main/resources/application.yml) и record [`JwtProperties`](../shared/src/main/java/course/ch11/auth/JwtProperties.java) для них, `TokenResponse`, `AuthController`.
- Библиотека: `spring-boot-starter-oauth2-resource-server` в [`build.gradle.kts`](../build.gradle.kts). В ней есть всё для работы с JWT, писать криптографию самому не нужно и **нельзя**.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`JwtTest.java`](../exercises/src/test/java/course/ch11/JwtTest.java).

## Что такое JWT

JSON Web Token — три части в Base64, через точку: `заголовок.данные.подпись`.

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbm4iLCJyb2xlcyI6WyJVU0VSIl0sImV4cCI6MTc3MjM3NjAwMH0.Kx3...
     заголовок                    данные (claims)                                   подпись
{"alg":"HS256"}       {"sub":"ann","roles":["USER"],"exp":1772376000}
```

- **Данные** (claims) — не секрет: их может прочитать кто угодно (вставь токен на jwt.io). Пароли и личные данные туда не кладут.
- **Подпись** — HMAC от заголовка и данных на **секретном ключе** сервера. Изменишь хоть букву в данных — подпись не сойдётся. Подделать подпись без ключа нельзя.
- Стандартные поля: `sub` — кто (subject), `iat` — когда выдан, `exp` — до когда действует, `iss` — кто выдал. Свои поля, например `roles`, добавляются рядом.

Сервер ничего не хранит: всё нужное есть в самом токене, достаточно проверить подпись и срок. Обратная сторона: выданный токен нельзя «отозвать» до истечения срока, поэтому срок делают коротким (минуты или час).

---

## Шаг 1. Выдача токена

### Теория

Токены подписывает `JwtEncoder`. Для подписи общим секретом (HMAC SHA-256) нужен ключ:

```java
@Bean
SecretKey jwtSigningKey(JwtProperties properties) {
    return new SecretKeySpec(Base64.getDecoder().decode(properties.secret()), "HmacSHA256");
}

@Bean
JwtEncoder jwtEncoder(SecretKey key) {
    return new NimbusJwtEncoder(new ImmutableSecret<>(key));
}
```

Сам токен собирают из полей и заголовка с алгоритмом:

```java
JwtClaimsSet claims = JwtClaimsSet.builder()
        .subject("ann")
        .issuedAt(now)
        .expiresAt(now.plus(Duration.ofMinutes(15)))
        .claim("scope", "read")
        .build();
JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
```

Ключ HS256 должен быть не короче 256 бит (32 байта). Секрет из `application.yml` — учебный. В настоящем проекте секрет приходит из переменной окружения (глава 12) и в репозиторий не попадает.

### Задание

1. В [`JwtConfig`](../exercises/src/main/java/course/ch11/security/JwtConfig.java) объяви всё, что нужно для подписи токенов секретом из `app.jwt.secret` алгоритмом HS256.
2. Реализуй `issue` в [`TokenService`](../exercises/src/main/java/course/ch11/auth/TokenService.java): подписанный токен для пользователя.
   - кто — имя пользователя;
   - роли — в поле `roles` списком, без префикса `ROLE_`;
   - время выдачи — сейчас, срок действия — `app.jwt.ttl` (1 час).

   Ответ: токен, тип `Bearer`, срок действия в секундах.

Что должно получиться (тест сам проверяет подпись тем же секретом):

| Вызов | Токен |
|---|---|
| `issue("ann", List.of("USER"))` | `sub` = ann, `roles` = [USER], `exp − iat` = 1 час; ответ `Bearer`, 3600 |
| `issue("admin", List.of("ADMIN"))` | `roles` = [ADMIN] |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*JwtTest.step01*"
```

---

## Шаг 2. Вход

### Теория

Проверку имени и пароля в Spring Security делает `AuthenticationManager`. Его собирают из провайдера, который знает, где искать пользователей и как сравнивать пароли:

```java
@Bean
AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
    provider.setPasswordEncoder(encoder);
    return new ProviderManager(provider);
}
```

Использование:

```java
Authentication result = authenticationManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(username, password));
result.getName();          // имя
result.getAuthorities();   // права: ROLE_USER...
```

Неверный пароль или неизвестное имя — `BadCredentialsException` (наследник `AuthenticationException`). Готовый `ApiErrors` превращает его в 401 с одним и тем же сообщением в обоих случаях: так нельзя узнать, существует ли пользователь.

### Задание

1. Объяви в `SecurityConfig`, как приложение проверяет имя и пароль: по пользователям из шага 2 урока 1 и хешам BCrypt.
2. Реализуй `login` в [`AuthService`](../exercises/src/main/java/course/ch11/auth/AuthService.java): проверить имя и пароль и выдать токен с ролями пользователя.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `POST /api/auth/login {"username": "admin", "password": "admin-password"}` | 200, токен `Bearer` на 3600 секунд, в нём `sub` = admin, `roles` = [ADMIN] |
| неверный пароль `ann` | 401 |
| неизвестный пользователь | 401 |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*JwtTest.step02*"
```

---

## Шаг 3. API принимает токен

### Теория

Клиент присылает токен в заголовке каждого запроса:

```
GET /api/me
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Писать свой фильтр не нужно: в Spring Security он есть — **resource server**. Достаточно включить его в цепочке и дать ему `JwtDecoder`, который проверяет подпись и срок:

```java
@Bean
JwtDecoder jwtDecoder(SecretKey key) {
    return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
}

http.oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));
```

Фильтр `BearerTokenAuthenticationFilter` находит заголовок, декодер проверяет подпись и `exp`, и если всё в порядке, в `SecurityContext` попадает пользователь с именем из `sub`. Нет токена, подпись не сходится, срок вышел — 401. Точка входа из шага 1 урока 1 больше не нужна: resource server отвечает 401 сам.

**Права из токена.** По умолчанию resource server ищет права в поле `scope` и даёт им префикс `SCOPE_`. Наши роли лежат в поле `roles`, а проверки ждут префикс `ROLE_`. Это настраивается конвертером:

```java
JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
authorities.setAuthoritiesClaimName("roles");
authorities.setAuthorityPrefix("ROLE_");
JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
converter.setJwtGrantedAuthoritiesConverter(authorities);

http.oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
```

### Задание

Сделай так, чтобы закрытые адреса API принимали токены из шага 2:

- запрос с действующим токеном в `Authorization: Bearer ...` выполняется от имени пользователя из токена, с его ролями в виде прав `ROLE_...`;
- без токена, с токеном, подписанным другим ключом, с просроченным или испорченным токеном — 401.

Что должно получиться:

| Запрос `GET /api/me` | Ответ |
|---|---|
| с токеном `ann` | 200, `{"username": "ann", "authorities": ["ROLE_USER"]}` |
| с просроченным токеном | 401 |
| с токеном, подписанным другим ключом | 401 |
| с `Bearer not-a-jwt` или без заголовка | 401 |

### Проверка

```bash
./gradlew :ch11-security-jwt:test --tests "*JwtTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch11-security-jwt:test --tests "*JwtTest"
```

Попробуй вживую: запусти `./gradlew :ch11-security-jwt:bootRun` и во втором терминале:

```bash
curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"ann\",\"password\":\"ann-password\"}"
```

Скопируй токен из ответа и подставь вместо `<token>`:

```bash
curl -s localhost:8080/api/me -H "Authorization: Bearer <token>"
```

Вставь токен на https://jwt.io и посмотри, что в нём видно всем.

Сравни с [эталоном](../solutions/src/main/java/course/ch11/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Где хранить токен на фронтенде

| Где | Плюсы | Минусы |
|---|---|---|
| память JS (состояние приложения) | недоступен другим вкладкам и скриптам после перезагрузки | теряется при обновлении страницы |
| `localStorage` | просто, переживает перезагрузку | доступен любому скрипту на странице: XSS-уязвимость = кража токена |
| cookie `HttpOnly` | недоступна скриптам | снова нужна защита от CSRF, сложнее настроить |

В учебном проекте токен хранят в памяти или `localStorage`. Подробнее — в главе 13.

## Что запомнить

| Задача | Как |
|---|---|
| ключ HS256 | `new SecretKeySpec(bytes, "HmacSHA256")`, не короче 32 байт |
| подписать | `NimbusJwtEncoder` + `JwtClaimsSet` + `JwsHeader.with(MacAlgorithm.HS256)` |
| проверить | `NimbusJwtDecoder.withSecretKey(key)` |
| проверить имя и пароль | `AuthenticationManager` с `DaoAuthenticationProvider` |
| принимать токены | `http.oauth2ResourceServer(o -> o.jwt(...))` |
| роли из своего поля | `JwtGrantedAuthoritiesConverter`: имя поля и префикс |

## Почитать глубже (необязательно)

- Spring Security — OAuth 2.0 Resource Server JWT: https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- RFC 7519 — JSON Web Token: https://datatracker.ietf.org/doc/html/rfc7519
- Dan Vega — Spring Security JWT (без сторонних библиотек): https://www.danvega.dev/blog/spring-security-jwt
