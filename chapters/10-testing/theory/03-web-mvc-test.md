# Урок 3. Тест контроллера: @WebMvcTest

В главе 07 тесты контроллеров поднимали **всё** приложение (`@SpringBootTest`). Это надёжно, но медленно и требует всех зависимостей, включая базу. Контроллер можно проверить отдельно: Spring поднимет только веб-слой, а сервис заменит мок. В уроке 2 шага: GET с ответом 200 и 404 и POST с проверкой тела запроса.

## Как проходить урок

- Проверяемый код: [`BookController.java`](../shared/src/main/java/course/ch10/web/BookController.java) (поведение — в Javadoc), обработчик ошибок [`ApiErrors.java`](../shared/src/main/java/course/ch10/web/ApiErrors.java), интерфейс `BookService`.
- Твои тесты: [`exercises/src/test/java/course/ch10/web/`](../exercises/src/test/java/course/ch10/web/).
- Эталон: [`solutions/src/test/java/course/ch10/web/`](../solutions/src/test/java/course/ch10/web/).

---

## Шаг 1. GET: ответ и ошибка

### Теория

**Тестовые срезы** (test slices) — аннотации, которые поднимают только часть приложения:

| Срез | Что поднимает | Для чего |
|---|---|---|
| `@WebMvcTest` | контроллеры, `@ControllerAdvice`, конвертеры JSON, валидацию, `MockMvc` | HTTP-слой |
| `@DataJpaTest` | сущности, репозитории, Flyway, транзакции | слой данных (урок 4) |
| `@SpringBootTest` | всё приложение | сквозные сценарии |

```java
@WebMvcTest(OrderController.class)             // только этот контроллер и общие веб-компоненты
class OrderControllerTest {

    @Autowired
    private MockMvc mvc;                        // отправляет запросы без настоящего сервера

    @MockitoBean
    private OrderService service;               // мок вместо бина сервиса в контексте Spring

    @Test
    void returnsOrder() throws Exception {
        when(service.find(1L)).thenReturn(Optional.of(new OrderDto(1L, "Ann")));

        mvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer").value("Ann"));
    }
}
```

- сервисов, репозиториев и базы в контексте нет, поэтому всё, что нужно контроллеру, подменяют `@MockitoBean` (аналог `@Mock`, но бин в контексте Spring);
- `MockMvc` и проверки `status()`, `jsonPath()`, `header()`, `content()` — те же, что в главе 07;
- обработчики ошибок (`@RestControllerAdvice`) срез подключает, поэтому превращение исключений в ответы тоже проверяется.

Что проверять в тесте контроллера: адрес и метод, коды ответов, форму JSON, заголовки, превращение ошибок в ответы. Бизнес-логику здесь не проверяют: её тестируют unit-тестами сервиса.

### Задание

Открой [`BookControllerGetTest.java`](../exercises/src/test/java/course/ch10/web/BookControllerGetTest.java). Напиши тесты `GET /api/books/{id}`:

- книга есть — ответ с книгой в JSON;
- книги нет — ответ «не найдено» в формате ProblemDetail.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант, который на несуществующую книгу отвечает 200 с пустым телом | хотя бы один тест падает |
| мутант, у которого «не найдено» превращается в 500 | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson3Check.step01*"
```

---

## Шаг 2. POST: создание и проверка тела

### Теория

Тело запроса передают строкой, вместе с типом:

```java
mvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"customer": "Ann"}
                        """))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/orders/7"));
```

В срезе работает и Bean Validation: запрос с ошибками в полях получит 400 ещё до вызова сервиса. Проверить «до сервиса дело не дошло» можно так же, как в уроке 2: `verify(service, never())...` или `verifyNoInteractions(service)`.

Для `when(service.create(request))` важно, чтобы объект запроса в тесте был **равен** тому, что соберёт Spring из JSON. С record это работает само: `equals` сравнивает поля.

### Задание

Открой [`BookControllerCreateTest.java`](../exercises/src/test/java/course/ch10/web/BookControllerCreateTest.java). Напиши тесты `POST /api/books`:

- правильный запрос — книга создаётся через сервис, ответ по правилам из Javadoc контроллера (код, заголовок, тело);
- пустое название — ответ «неверный запрос», и сервис не вызывается.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант, который отвечает 200 без заголовка Location | хотя бы один тест падает |
| мутант, который не проверяет тело запроса | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson3Check.step02*"
```

---

## Урок пройден

```bash
./gradlew :ch10-testing:test --tests "*Lesson3Check"
```

Сравни с [эталоном](../solutions/src/test/java/course/ch10/web/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| тест только веб-слоя | `@WebMvcTest(XxxController.class)` |
| мок бина в контексте Spring | `@MockitoBean` (раньше — `@MockBean`) |
| запрос | `mvc.perform(get(...))`, `post(...).contentType(...).content(...)` |
| проверки ответа | `status()`, `jsonPath()`, `header()`, `content().contentTypeCompatibleWith(...)` |

## Почитать глубже (необязательно)

- Spring Boot — Auto-configured Spring MVC Tests: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.spring-mvc-tests
- Baeldung — Testing in Spring Boot: https://www.baeldung.com/spring-boot-testing
