# Урок 2. REST-контроллер: CRUD

REST API — это то, с чем ты работаешь каждый день с другой стороны: React-приложение вызывает `fetch("/api/books")`, а бэкенд отвечает JSON. В этом уроке ты пишешь эту другую сторону — полный набор операций с каталогом книг. В уроке 5 шагов.

## Как проходить урок

- Код пишется в [`BookController.java`](../exercises/src/main/java/course/ch07/books/BookController.java). Класс почти пустой: аннотации, конструктор и методы ты пишешь сам.
- Готовые классы в [`shared/.../books/`](../shared/src/main/java/course/ch07/books/): record `Book(id, isbn, title, author, year, priceCents)`, record `BookRequest` (данные книги без `id`) и бин `BookStore` — каталог в памяти с четырьмя книгами. Его методы описаны в комментариях.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`BookControllerTest.java`](../exercises/src/test/java/course/ch07/BookControllerTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай: [`solutions/.../BookController.java`](../solutions/src/main/java/course/ch07/books/BookController.java).

## Соглашения REST

REST — не протокол, а набор договорённостей о том, как оформлять HTTP API. Главная идея: адрес обозначает **ресурс** (существительное), а HTTP-метод — **действие** над ним.

| Действие | Метод и адрес | Успешный ответ |
|---|---|---|
| список | `GET /api/books` | `200` + массив |
| один объект | `GET /api/books/42` | `200` + объект, или `404` |
| создать | `POST /api/books` + JSON в теле | `201 Created` + заголовок `Location` + созданный объект |
| заменить | `PUT /api/books/42` + JSON в теле | `200` + объект, или `404` |
| удалить | `DELETE /api/books/42` | `204 No Content` (без тела), или `404` |

Глаголов в адресах нет: не `/api/getBooks` и не `/api/books/delete/42`. Фильтры и сортировка — в строке запроса: `/api/books?author=martin`.

---

## Шаг 1. Список

### Теория

Контроллер — обычный бин, поэтому зависимости он получает через конструктор, как любой сервис из главы 06. Контроллер не хранит данные и не содержит бизнес-логики: он принимает HTTP-запрос, вызывает сервис и превращает результат в HTTP-ответ.

Если метод возвращает список объектов, Spring превращает его в JSON-массив.

### Задание

Открой `BookController.java`. Сделай его REST-контроллером, который получает каталог `BookStore` и обрабатывает запросы по адресу `/api/books`.

Первый обработчик: `GET /api/books` возвращает все книги каталога.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/books` | `200`, массив из 4 книг; первая — `{"id": 1, "title": "Clean Code", ...}` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest.step01*"
```

---

## Шаг 2. Фильтр в строке запроса

### Теория

Необязательный параметр строки запроса из урока 1:

```java
@RequestParam(required = false) String status     // нет параметра — null
```

У `BookStore` есть отдельный метод для поиска по автору. Выбор между «все» и «отфильтрованные» — ровно та работа, которая подходит контроллеру.

### Задание

Добавь в `GET /api/books` необязательный параметр `author`. Если он указан, в ответе только книги, в имени автора которых встречается этот текст (без учёта регистра). Если не указан — все книги, как в шаге 1.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/books?author=martin` | Clean Code, Clean Architecture |
| `GET /api/books?author=tolstoy` | пустой массив |
| `GET /api/books` | все 4 книги |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest.step02*"
```

---

## Шаг 3. Один объект или 404

### Теория

Когда нужно управлять не только телом, но и **статусом** или **заголовками** ответа, метод возвращает `ResponseEntity<T>`:

```java
ResponseEntity.ok(order)                 // 200 + тело
ResponseEntity.notFound().build()        // 404 без тела
ResponseEntity.noContent().build()       // 204 без тела
ResponseEntity.status(HttpStatus.ACCEPTED).body(order)
```

Если сервис возвращает `Optional`, его удобно превратить в ответ цепочкой из главы 02: `map` для случая «нашлось», `orElse` для «не нашлось».

**Content negotiation.** В проект подключена библиотека Jackson XML (см. `build.gradle.kts`). Поэтому тот же обработчик умеет отвечать и в XML: Spring смотрит на заголовок `Accept` запроса и выбирает формат. Писать для этого ничего не нужно.

```bash
curl -H "Accept: application/xml" http://localhost:8080/api/books/3
```

### Задание

Добавь обработчик `GET /api/books/{id}`. Он возвращает книгу с указанным идентификатором, а если её нет — ответ `404` без тела.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/books/3` | `200`, книга Dune |
| `GET /api/books/99` | `404` |
| `GET /api/books/3` с заголовком `Accept: application/xml` | `200`, XML с `<title>Dune</title>` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest.step03*"
```

---

## Шаг 4. Создание

### Теория

Данные новой книги приходят в теле запроса в формате JSON. Параметр с аннотацией `@RequestBody` получает тело, уже превращённое Jackson в объект:

```java
@PostMapping
public ResponseEntity<Order> create(@RequestBody OrderRequest request) { ... }
```

Клиент не присылает `id`: его выдаёт сервер. Поэтому тело запроса описывается отдельным типом (`BookRequest`), а не тем же `Book`.

По соглашению REST успешное создание отвечает статусом `201 Created` и заголовком `Location` с адресом нового объекта. Это делает один вызов:

```java
ResponseEntity.created(URI.create("/api/orders/" + created.id())).body(created)
```

### Задание

Добавь обработчик `POST /api/books`. Он создаёт книгу по данным из тела запроса и отвечает созданной книгой со статусом `201` и адресом новой книги в заголовке `Location`.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `POST /api/books` с JSON новой книги | `201`, `Location: /api/books/5`, тело — книга с `id` 5 |
| затем `GET /api/books/5` | `200`, та же книга |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest.step04*"
```

---

## Шаг 5. Изменение и удаление

### Теория

Нового почти нет: `@PutMapping` и `@DeleteMapping` устроены так же, как `@GetMapping` и `@PostMapping`. Обработчик может одновременно брать `id` из адреса и данные из тела.

Метод, который ничего не возвращает в теле, объявляют как `ResponseEntity<Void>`.

`PUT` по соглашению **заменяет** объект целиком. Для частичного изменения существует `PATCH`, но он встречается реже.

### Задание

Добавь два обработчика:

- `PUT /api/books/{id}` заменяет данные книги данными из тела запроса и возвращает обновлённую книгу. Если книги нет — `404`.
- `DELETE /api/books/{id}` удаляет книгу и отвечает `204` без тела. Если книги нет — `404`.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `PUT /api/books/1` с новыми данными | `200`, книга с `id` 1 и новыми данными |
| `PUT /api/books/99` | `404` |
| `DELETE /api/books/2` | `204` |
| затем `GET /api/books/2` | `404` |
| ещё раз `DELETE /api/books/2` | `404` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest.step05*"
```

---

## Урок пройден

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*BookControllerTest"
```

Должно быть `passed 5 / 5`. Сравни с [эталоном](../solutions/src/main/java/course/ch07/books/BookController.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

Запусти приложение (`./gradlew :ch07-spring-boot-rest:bootRun`) и открой **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`. Это автоматически сгенерированная документация твоего API: в ней видны все эндпоинты, и любой запрос можно отправить прямо со страницы. Её создаёт библиотека springdoc по аннотациям контроллеров. Фронтенд-разработчики обычно знакомятся с API именно так.

## Что запомнить

| Задача | Как |
|---|---|
| тело запроса | `@RequestBody` |
| управлять статусом и заголовками | вернуть `ResponseEntity<T>` |
| `200` | `ResponseEntity.ok(body)` |
| `201` + `Location` | `ResponseEntity.created(uri).body(body)` |
| `204` | `ResponseEntity.noContent().build()` |
| `404` | `ResponseEntity.notFound().build()` |
| JSON или XML | по заголовку `Accept`, автоматически |

## Почитать глубже (необязательно)

- Spring Framework Reference — Annotated Controllers: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html
- Baeldung — Using Spring ResponseEntity: https://www.baeldung.com/spring-response-entity
- Microsoft — RESTful web API design (хорошее руководство по соглашениям): https://learn.microsoft.com/en-us/azure/architecture/best-practices/api-design
- springdoc-openapi: https://springdoc.org/
