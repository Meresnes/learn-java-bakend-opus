# Глава 07. Spring Boot и REST API

**Время:** ~8–10 часов · **Модуль Gradle:** `:ch07-spring-boot-rest`

## Цели главы

- Создавать приложение на Spring Boot: главный класс, стартеры, автоконфигурация, `application.yml`.
- Писать REST-контроллеры: адреса, параметры, тело запроса, статусы ответа.
- Разделять внутреннюю модель и DTO, проверять входные данные аннотациями.
- Обрабатывать ошибки в одном месте и отдавать их в стандартном формате `ProblemDetail`.

Это первая глава, где получается настоящий бэкенд, к которому может обращаться твой React-фронтенд. Данные пока хранятся в памяти; в главе 08 их место займёт PostgreSQL.

## Перед началом

База данных и Docker не нужны. Приложение можно запустить по-настоящему:

```bash
./gradlew :ch07-spring-boot-rest:bootRun
```

Сервер стартует на `http://localhost:8080`, остановка — `Ctrl+C`. После урока 2 открой `http://localhost:8080/swagger-ui/index.html`: там автоматическая документация твоего API, и любой запрос можно отправить прямо со страницы.

## Уроки

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

| # | Урок (теория и задания по шагам) | Файлы с кодом | Тесты |
|---|---|---|---|
| 1 | [Spring Boot: первое приложение](theory/01-spring-boot.md) | `LibraryApplication`, пакет [`hello`](exercises/src/main/java/course/ch07/hello/), `application.yml` | `SpringBootBasicsTest` |
| 2 | [REST-контроллер: CRUD](theory/02-rest-controller.md) | [`BookController`](exercises/src/main/java/course/ch07/books/BookController.java) | `BookControllerTest` |
| 3 | [DTO и проверка входных данных](theory/03-dto-validation.md) | пакет [`members`](exercises/src/main/java/course/ch07/members/) | `MemberApiTest` |
| 4 | [Обработка ошибок](theory/04-error-handling.md) | [`ApiExceptionHandler`](exercises/src/main/java/course/ch07/errors/ApiExceptionHandler.java) | `ErrorHandlingTest` |

Готовые классы лежат в [`shared/`](shared/src/main/java/course/ch07/): хранилища книг и читателей в памяти, модели, исключения.

Все тесты главы поднимают приложение целиком. **Пока не сделан шаг 1 урока 1, красными будут все тесты главы** с сообщением `Unable to find a @SpringBootConfiguration`. Это нормально: начни с него.

```bash
./gradlew :ch07-spring-boot-rest:test
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest"
./gradlew :ch07-spring-boot-rest:test -Psolutions
```

Запросы к запущенному приложению удобно отправлять через `curl`:

```bash
curl http://localhost:8080/api/books
```

```bash
curl -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"isbn\":\"9781492078005\",\"title\":\"Learning SQL\",\"author\":\"Alan Beaulieu\",\"year\":2020,\"priceCents\":4550}"
```

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Что делает аннотация `@SpringBootApplication` и почему главный класс кладут в корневой пакет?
   <details><summary>Ответ</summary>Она объединяет <code>@Configuration</code>, <code>@ComponentScan</code> и <code>@EnableAutoConfiguration</code>. Сканирование идёт от пакета главного класса вниз, поэтому классы выше или рядом он не найдёт.</details>
2. Что такое автоконфигурация?
   <details><summary>Ответ</summary>Готовые конфигурации Spring Boot с условиями: если в проекте есть библиотека и нет своего бина, Boot создаёт стандартный. Свой бин всегда заменяет автоматический.</details>
3. Чем `@PathVariable` отличается от `@RequestParam`?
   <details><summary>Ответ</summary><code>@PathVariable</code> берёт значение из части адреса (<code>/books/42</code>) и обычно обозначает конкретный ресурс. <code>@RequestParam</code> — из строки запроса (<code>?author=martin</code>), обычно для фильтров, сортировки, страниц.</details>
4. Какой ответ правильный при успешном создании объекта через `POST`?
   <details><summary>Ответ</summary><code>201 Created</code>, заголовок <code>Location</code> с адресом нового объекта и сам созданный объект в теле.</details>
5. Зачем отдельный DTO, если можно вернуть внутренний объект?
   <details><summary>Ответ</summary>Чтобы не отдать лишнее (хеш пароля, служебные поля) и чтобы менять внутреннюю модель, не ломая контракт с фронтендом. Для входа свой DTO: в нём нет полей, которые выдаёт сервер.</details>
6. Что будет, если поставить `@NotBlank` на поле DTO, но забыть `@Valid` в контроллере?
   <details><summary>Ответ</summary>Проверка не выполнится: аннотации описывают правила, а запускает проверку <code>@Valid</code>. Неправильные данные дойдут до сервиса.</details>
7. Почему в ответе на неожиданную ошибку нельзя показывать текст исключения?
   <details><summary>Ответ</summary>В нём бывают адреса серверов, имена таблиц, фрагменты SQL и даже пароли. Клиент получает нейтральное сообщение, подробности пишутся в лог.</details>
