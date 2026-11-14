# Урок 4. Репозитории на настоящей базе: @DataJpaTest и Testcontainers

Запросы к базе бессмысленно проверять на моках: мок вернёт то, что ему сказали, а ошибка в JPQL или SQL так и останется. Репозитории тестируют на настоящей базе — той же, что в продакшене. **Testcontainers** запускает PostgreSQL в Docker-контейнере на время тестов и выбрасывает его после. В уроке 2 шага: свой запрос `@Query` и производный запрос.

## Как проходить урок

- Нужен запущенный **Docker Desktop**. Контейнер с PostgreSQL Testcontainers поднимет сам, `docker compose` для этого урока не нужен.
- Проверяемый код: [`BookJpaRepository.java`](../shared/src/main/java/course/ch10/data/BookJpaRepository.java), сущность `BookEntity`, миграция Flyway [`V1__create_books.sql`](../shared/src/main/resources/db/migration/V1__create_books.sql).
- Твои тесты: [`exercises/src/test/java/course/ch10/data/`](../exercises/src/test/java/course/ch10/data/).
- Эталон: [`solutions/src/test/java/course/ch10/data/`](../solutions/src/test/java/course/ch10/data/).

---

## Шаг 1. Контейнер с базой и тест запроса

### Теория

`@DataJpaTest` поднимает только слой данных: сущности, репозитории, Flyway. Каждый тест выполняется в транзакции, которая в конце **откатывается**: данные, добавленные тестом, не видны следующему.

По умолчанию `@DataJpaTest` подменяет базу встроенной (H2). Так делать не стоит: у H2 свой диалект SQL, и запрос, который работает в H2, может не работать в PostgreSQL, и наоборот. Подмену отключают и подключают контейнер:

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)  // не подменять базу на H2
@Testcontainers                                                               // управлять контейнерами
class OrderRepositoryTest {

    @Container                    // запустить перед тестами класса, остановить после
    @ServiceConnection            // передать адрес, логин и пароль контейнера в настройки Spring
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private OrderRepository orders;

    @Test
    void findsOpenOrders() {
        orders.save(new OrderEntity("Ann", Status.OPEN));
        orders.save(new OrderEntity("Bob", Status.CLOSED));

        assertThat(orders.findOpen()).extracting(OrderEntity::getCustomer).containsExactly("Ann");
    }
}
```

- поле контейнера `static`: один контейнер на весь класс, а не на каждый тест;
- `@ServiceConnection` (Spring Boot 3.1+) избавляет от ручной передачи адреса базы;
- Flyway применит миграции к пустой базе контейнера, как при первом запуске приложения;
- первый запуск скачивает образ, дальше старт контейнера занимает пару секунд.

**Данные теста — в самом тесте.** Тест сам кладёт в базу ровно то, что нужно для проверки (в `@BeforeEach` или в начале метода), и не зависит от того, что там было до него. Подбирай данные так, чтобы ошибка в запросе меняла результат: если проверяешь «только книги с экземплярами», среди данных должна быть подходящая по названию книга без экземпляров.

`extracting(...)` превращает список объектов в список значений одного поля, и его удобно сравнивать через `containsExactly`, где важен и порядок.

### Задание

Открой [`BookSearchRepositoryTest.java`](../exercises/src/test/java/course/ch10/data/BookSearchRepositoryTest.java). Напиши тесты метода `searchAvailable` на PostgreSQL в контейнере. Тесты проверяют все условия из Javadoc метода: наличие экземпляров, поиск по части названия без учёта регистра, порядок.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант, который находит книги без свободных экземпляров | хотя бы один тест падает |
| мутант, который учитывает регистр букв | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson4Check.step01*"
```

---

## Шаг 2. Производный запрос

### Теория

Производные запросы (`findByAuthorOrderByPublishedYearAsc`) Spring Data строит по имени метода, и кажется, что тестировать там нечего. Но имя метода — тоже код, который пишут руками: перепутанное поле, `Desc` вместо `Asc`, `Containing` вместо точного совпадения. Тест закрепляет поведение, на которое рассчитывает сервис.

Повторять объявление контейнера в каждом классе необязательно. Общую часть выносят в абстрактный базовый класс с `static` контейнером: так все тест-классы используют один и тот же контейнер, и тесты идут быстрее. Для двух классов этого урока можно обойтись и копией.

### Задание

Открой [`BookAuthorRepositoryTest.java`](../exercises/src/test/java/course/ch10/data/BookAuthorRepositoryTest.java). Напиши тесты метода `findByAuthorOrderByPublishedYearAsc`: отбор книг автора и их порядок.

Что должно получиться:

| Проверка | Результат |
|---|---|
| твои тесты на правильном коде | все проходят |
| мутант, у которого книги идут от новых к старым | хотя бы один тест падает |

### Проверка

```bash
./gradlew :ch10-testing:test --tests "*Lesson4Check.step02*"
```

---

## Урок пройден

```bash
./gradlew :ch10-testing:test
```

Должно быть `passed 10 / 10`. Сравни с [эталоном](../solutions/src/test/java/course/ch10/data/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Пирамида тестирования

```
            ▲   мало, медленные, проверяют всё вместе
           ╱ ╲        @SpringBootTest + Testcontainers: сквозные сценарии
          ╱───╲
         ╱     ╲      @WebMvcTest, @DataJpaTest: один слой на настоящей технологии
        ╱───────╲
       ╱         ╲    unit-тесты: классы и сервисы с моками
      ╱───────────╲
            ▼   много, быстрые, точно показывают место ошибки
```

| Что проверить | Каким тестом |
|---|---|
| расчёт, правило, ветвление | unit-тест (урок 1) |
| сервис: решения и побочные эффекты | unit-тест с моками (урок 2) |
| HTTP: адреса, коды, JSON, ошибки, валидация | `@WebMvcTest` (урок 3) |
| запросы, ограничения базы, миграции | `@DataJpaTest` + Testcontainers (урок 4) |
| «всё вместе работает» | несколько `@SpringBootTest` (мини-проект 3) |

## Что запомнить

| Задача | Как |
|---|---|
| тест слоя данных | `@DataJpaTest` |
| не подменять базу на H2 | `@AutoConfigureTestDatabase(replace = Replace.NONE)` |
| контейнер на класс тестов | `@Testcontainers` + `@Container static ...Container` |
| настройки подключения из контейнера | `@ServiceConnection` |
| значения одного поля из списка | `extracting(Entity::getField)` |

## Почитать глубже (необязательно)

- Testcontainers — Getting started: https://testcontainers.com/guides/testing-spring-boot-rest-api-using-testcontainers/
- Spring Boot — Testcontainers: https://docs.spring.io/spring-boot/reference/testing/testcontainers.html
- Martin Fowler — The Practical Test Pyramid: https://martinfowler.com/articles/practical-test-pyramid.html
