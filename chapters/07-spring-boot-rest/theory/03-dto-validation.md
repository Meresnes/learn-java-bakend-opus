# Урок 3. DTO и проверка входных данных

В уроке 2 контроллер отдавал наружу тот же объект, что хранится внутри приложения. Для книги это допустимо. Но у читателя внутри есть хеш пароля, и его нельзя отдавать ни при каких условиях. А данные, которые присылает клиент, нужно проверять: пустое имя, неверный e-mail, слишком короткий пароль. В уроке 3 шага.

## Как проходить урок

- Работаешь с файлами пакета [`members/`](../exercises/src/main/java/course/ch07/members/): `MemberResponse`, `RegisterMemberRequest`, `MemberController`.
- Готовые классы в [`shared/.../members/`](../shared/src/main/java/course/ch07/members/): record `Member(id, name, email, passwordHash, registeredOn)` и бин `MemberStore` (в нём один читатель Ann с `id` 1).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`MemberApiTest.java`](../exercises/src/test/java/course/ch07/MemberApiTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../members/`](../solutions/src/main/java/course/ch07/members/).

## Что такое DTO

**DTO** (Data Transfer Object) — объект, который описывает, что именно передаётся через границу приложения. Внутренняя модель и DTO — разные классы:

```
Клиент ──RegisterMemberRequest──► Контроллер ──► MemberStore ──► Member (внутри)
Клиент ◄──MemberResponse───────── Контроллер ◄──────────────────────┘
```

Зачем разделять:

- **безопасность**: во внутренней модели есть поля, которые нельзя показывать (хеш пароля, служебные отметки);
- **стабильность API**: внутреннюю модель можно менять (в главе 08 она станет JPA-сущностью), а контракт с фронтендом остаётся прежним;
- **разные формы**: при создании клиент присылает пароль, но не присылает `id`; в ответе есть `id`, но нет пароля.

Для фронтендера это знакомо: тип ответа API в TypeScript (`MemberDto`) почти никогда не совпадает с тем, что лежит в базе на сервере.

DTO обычно — record. Превращение модели в DTO пишут статическим методом `from` прямо в DTO или в отдельном классе-маппере. В главе 09 появится библиотека MapStruct, которая генерирует такие методы.

---

## Шаг 1. Ответ без лишних полей

### Теория

Компоненты record DTO — это ровно те поля, которые попадут в JSON. Чего нет в record, того нет и в ответе.

Статический метод-фабрика создаёт DTO из модели:

```java
public record OrderResponse(Long id, String status) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.id(), order.status().name());
    }
}
```

Даты `LocalDate` Spring Boot отдаёт строкой `ГГГГ-ММ-ДД`: его `ObjectMapper` уже настроен так, как ты настраивал свой в главе 04.

`MemberStore.getById` бросает исключение, если читателя нет. Что с этим делать, будет в уроке 4. Сейчас запрашивай только существующих читателей.

### Задание

1. Открой `MemberResponse.java`. Опиши в record данные читателя, которые можно показывать клиенту: идентификатор, имя, e-mail и дату регистрации. Хеша пароля среди них быть не должно. Напиши метод `from`, который превращает `Member` в `MemberResponse`.
2. Открой `MemberController.java`. Сделай его контроллером для адреса `/api/members` с обработчиком `GET /api/members/{id}`, который возвращает читателя в виде `MemberResponse`.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/members/1` | `{"id": 1, "name": "Ann", "email": "ann@mail.com", "registeredOn": "2026-01-10"}`, поля `passwordHash` нет |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*MemberApiTest.step01*"
```

---

## Шаг 2. Регистрация

### Теория

Тело запроса на регистрацию описывает свой DTO — `RegisterMemberRequest` с именем, e-mail и паролем. Он уже готов. Пароль в нём есть, потому что клиент его присылает, но в ответ пароль не попадает никогда: ответ строится из `MemberResponse`.

Остальное ты знаешь по уроку 2: `@RequestBody`, статус `201`, заголовок `Location`.

### Задание

Добавь в `MemberController` обработчик `POST /api/members`. Он регистрирует читателя по данным из тела запроса (метод `register` у `MemberStore`) и отвечает данными нового читателя со статусом `201` и адресом читателя в заголовке `Location`.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `POST /api/members` с `{"name": "Bob", "email": "bob@mail.com", "password": "very-secret-1"}` | `201`, `Location: /api/members/2`, тело — читатель Bob с `id` 2 и датой регистрации; ни пароля, ни хеша |
| затем `GET /api/members/2` | `200`, e-mail `bob@mail.com` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*MemberApiTest.step02*"
```

---

## Шаг 3. Проверка данных

### Теория

Данным от клиента нельзя доверять: форма на фронтенде проверяет поля, но запрос можно отправить и в обход неё — `curl`, Postman, чужой скрипт. Поэтому сервер всегда проверяет вход сам.

В Java для этого есть стандарт **Bean Validation**: правила описываются аннотациями на полях (или компонентах record), а проверку выполняет библиотека. Стартер `spring-boot-starter-validation` уже подключён.

```java
public record CreateProductRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull @Positive Long priceCents,
        @Email String supportEmail) {
}
```

Основные аннотации (пакет `jakarta.validation.constraints`):

| Аннотация | Правило |
|---|---|
| `@NotNull` | значение задано |
| `@NotBlank` | строка задана и не из одних пробелов |
| `@Size(min, max)` | длина строки или размер коллекции в пределах |
| `@Email` | похоже на e-mail |
| `@Min`, `@Max`, `@Positive` | ограничения для чисел |
| `@Pattern(regexp = "...")` | строка подходит под регулярное выражение |

Важная особенность: многие аннотации **пропускают `null`**. `@Size` и `@Email` считают пустое значение допустимым, проверка «значение обязательно» — отдельная аннотация. Поэтому их часто ставят вместе: `@NotBlank @Email`.

Сами по себе аннотации ничего не делают. Проверку включает `@Valid` перед параметром контроллера:

```java
public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request)
```

Если данные не прошли проверку, метод контроллера **даже не вызывается**: Spring сразу отвечает `400 Bad Request`. Как сделать этот ответ понятным для фронтенда, будет в уроке 4.

### Задание

Регистрация должна принимать только правильные данные:

- имя задано, не из одних пробелов и не длиннее 100 символов;
- e-mail задан и похож на e-mail;
- пароль задан, длиной от 8 до 64 символов.

На любые неправильные данные сервер отвечает `400`, и читатель не создаётся.

Что должно получиться:

| Тело запроса | Ответ |
|---|---|
| имя из пробелов | `400` |
| e-mail `not-an-email` или пустой | `400` |
| пароль `short` | `400` |
| пароля нет вовсе | `400` |
| имя из 101 символа | `400` |
| правильные данные (шаг 2) | `201` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*MemberApiTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*MemberApiTest"
```

Должно быть `passed 3 / 3`. Сравни с [эталоном](../solutions/src/main/java/course/ch07/members/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Тема | Правило |
|---|---|
| ответ API | отдельный record-DTO, не внутренняя модель |
| запрос API | свой DTO без серверных полей (`id`, даты создания) |
| превращение модели в DTO | статический метод `from` или маппер |
| правила проверки | аннотации `@NotBlank`, `@Size`, `@Email`... на DTO запроса |
| включить проверку | `@Valid` перед `@RequestBody` |
| `@Size`, `@Email` и `null` | пропускают; обязательность — отдельной аннотацией |

## Почитать глубже (необязательно)

- Spring Guides — Validating Form Input: https://spring.io/guides/gs/validating-form-input
- Baeldung — Validation in Spring Boot: https://www.baeldung.com/spring-boot-bean-validation
- Jakarta Bean Validation — список встроенных ограничений: https://jakarta.ee/specifications/bean-validation/3.0/jakarta-bean-validation-spec-3.0.html#builtinconstraints
