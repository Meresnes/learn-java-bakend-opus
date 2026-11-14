# Урок 1. Сущности и репозитории

В главе 05 ты писал DAO руками: SQL-запрос, параметры, перекладывание колонок `ResultSet` в поля объекта. В этой главе эту работу берут на себя **JPA** и **Hibernate**, а **Spring Data JPA** избавляет даже от написания самого DAO: достаточно объявить интерфейс. В уроке 3 шага.

## Подготовка

Нужна запущенная база: в корне проекта `docker compose up -d`. Таблицы главы лежат в отдельной схеме `ch08`.

Тесты перед **каждой** проверкой пересоздают схему: Flyway удаляет её, применяет миграции и заливает тестовые данные из [`afterMigrate.sql`](../exercises/src/test/resources/db/testdata/afterMigrate.sql). Испортить данные невозможно.

Готовые настройки приложения лежат в [`application.yml`](../shared/src/main/resources/application.yml), таблицы создаёт готовая миграция [`V1__create_authors_and_books.sql`](../shared/src/main/resources/db/migration/V1__create_authors_and_books.sql). Загляни в оба файла.

## Как проходить урок

- Работаешь с файлами [`Author.java`](../exercises/src/main/java/course/ch08/library/Author.java) и [`AuthorRepository.java`](../exercises/src/main/java/course/ch08/library/AuthorRepository.java).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`EntitiesTest.java`](../exercises/src/test/java/course/ch08/EntitiesTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../library/`](../solutions/src/main/java/course/ch08/library/).

## JPA, Hibernate, Spring Data: кто есть кто

| Слой | Что это | Что делает |
|---|---|---|
| **JPA** (Jakarta Persistence) | стандарт: интерфейсы и аннотации `jakarta.persistence.*` | описывает, как объекты связаны с таблицами |
| **Hibernate** | реализация JPA | генерирует SQL, загружает и сохраняет объекты |
| **Spring Data JPA** | надстройка Spring | создаёт реализацию репозитория по интерфейсу |

Весь этот подход называется **ORM** (Object-Relational Mapping) — отображение объектов на таблицы. Во фронтенд-мире близкие аналоги — Prisma и TypeORM.

---

## Шаг 1. Сущность

### Теория

**Сущность** (entity) — класс, объекты которого хранятся в таблице. Один объект — одна строка, одно поле — одна колонка.

```java
@Entity                                         // класс — сущность JPA
@Table(name = "customers")                      // таблица (по умолчанию — по имени класса)
public class Customer {

    @Id                                         // первичный ключ
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // значение выдаёт база (BIGSERIAL)
    private Long id;

    private String fullName;                    // колонка full_name — имя выводится само

    protected Customer() { }                    // обязательный конструктор без параметров

    public Customer(String fullName) { this.fullName = fullName; }
    ...
}
```

Что важно знать:

- **Имена колонок.** Spring Boot переводит имена полей из `camelCase` в `snake_case`: поле `priceCents` ↔ колонка `price_cents`. Если имя другое, его задают `@Column(name = "...")`.
- **Конструктор без параметров.** Hibernate создаёт объект пустым и потом заполняет поля. Конструктор может быть `protected`, чтобы им не пользовался обычный код.
- **Сущность — не record.** Hibernate меняет поля объекта, а поля record неизменяемы. Сущность — обычный класс с геттерами (сеттеры — только там, где поле действительно можно менять).
- **`id` — объект `Long`, а не `long`.** У нового, ещё не сохранённого объекта идентификатора нет, и поле равно `null`.

В [`application.yml`](../shared/src/main/resources/application.yml) стоит `ddl-auto: validate`. При старте Hibernate сверяет сущности со схемой базы и отказывается запускаться, если колонки не совпадают. Таблицы он не создаёт и не меняет: этим занимается Flyway (урок 3).

`EntityManager` — главный объект JPA для работы с сущностями. Тест урока использует его напрямую: `em.find(Author.class, 1L)` загружает автора по идентификатору. В своём коде ты почти всегда будешь работать через репозитории.

Поле `books` в классе пока помечено `@Transient` («не хранить в базе»). Связи — тема урока 2, пока не трогай его.

### Задание

Открой `Author.java`. Сделай класс сущностью, которая хранится в таблице `authors`. Идентификатор выдаёт база. Остальной код класса менять не нужно.

Колонки таблицы `authors`: `id`, `name`, `country`.

Что должно получиться:

| Код | Результат |
|---|---|
| `em.find(Author.class, 1L)` | автор Robert Martin из США |
| запрос `select a from Author a order by a.id` | 5 авторов: Robert Martin, Joshua Bloch, Frank Herbert, Yuval Harari, Leo Tolstoy |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*EntitiesTest.step01*"
```

Если Hibernate при старте пишет `Schema-validation: missing column` или `wrong column type`, сущность не совпадает с таблицей: проверь имена полей.

---

## Шаг 2. Репозиторий

### Теория

В главе 05 DAO состоял из интерфейса и реализации на JDBC. В Spring Data реализацию писать не нужно. Достаточно объявить интерфейс, унаследованный от `JpaRepository<Сущность, ТипИдентификатора>`, и Spring при старте сам создаст бин-реализацию:

```java
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
```

Аннотация `@Repository` не нужна: Spring Boot находит такие интерфейсы сам.

Из коробки репозиторий умеет всё, что ты писал руками в главе 05:

| Метод | Что делает |
|---|---|
| `save(entity)` | вставляет новый объект или обновляет существующий; возвращает сохранённый объект с `id` |
| `findById(id)` | `Optional` с объектом |
| `findAll()` | все объекты |
| `existsById(id)`, `count()` | проверка и количество |
| `deleteById(id)`, `delete(entity)` | удаление |

Под капотом всё тот же JDBC: соединение, `PreparedStatement`, транзакция. Просто этот код написан один раз внутри Spring Data.

### Задание

Открой `AuthorRepository.java`. Сделай его репозиторием Spring Data для сущности `Author` с идентификатором типа `Long`. Методы-заглушки шага 3 пока не трогай.

Что должно получиться:

| Код | Результат |
|---|---|
| `count()` | `5` |
| `findById(4L)` | Yuval Harari |
| `save(new Author("Kent Beck", "USA"))` | автор с `id` 6, строка появилась в таблице |
| `deleteById(5L)`, затем `existsById(5L)` | `false` |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*EntitiesTest.step02*"
```

---

## Шаг 3. Запросы по имени метода

### Теория

Spring Data умеет строить запрос по **имени метода** репозитория. Имя разбирается на части:

```java
List<Customer> findByCityOrderByFullNameAsc(String city);
//             find By City  OrderBy FullName Asc
//                     WHERE city = ?  ORDER BY full_name ASC
```

| Часть имени | SQL |
|---|---|
| `findBy...`, `existsBy...`, `countBy...`, `deleteBy...` | что сделать |
| `City` | `city = ?` |
| `CityAndAge` / `CityOrAge` | `AND` / `OR` |
| `AgeGreaterThan`, `AgeLessThan`, `AgeBetween` | `>`, `<`, `BETWEEN` |
| `NameContaining`, `NameStartingWith` | `LIKE '%x%'`, `LIKE 'x%'` |
| `...IgnoreCase` | без учёта регистра |
| `CityIsNull` | `city IS NULL` |
| `OrderByNameAsc`, `...Desc` | сортировка |

Имена берутся из **полей сущности**, а не из колонок таблицы. Параметры метода подставляются по порядку. Тип результата тоже подсказывает запрос: `List`, `Optional`, `boolean` (для `existsBy`), `long` (для `countBy`).

Spring проверяет имена методов при старте. Опечатка в имени поля (`findByCountyOrderByName`) не даст приложению запуститься, и в сообщении будет сказано, какого свойства нет.

В интерфейсе сейчас три **default-метода** с телом: это заглушки, чтобы код компилировался. Spring Data вызывает default-методы как есть и запрос из их имени не строит. Чтобы метод стал запросом, тело нужно убрать: остаётся объявление метода, как у обычного метода интерфейса.

### Задание

Замени три заглушки в `AuthorRepository.java` настоящими методами репозитория. Имена и параметры сохрани: их вызывают тесты.

- `findByCountryOrderByNameAsc` — авторы указанной страны по имени;
- `findByNameContainingIgnoreCase` — авторы, в имени которых есть текст, без учёта регистра;
- `existsByNameIgnoreCase` — есть ли автор с таким именем (целиком), без учёта регистра.

Что должно получиться:

| Код | Результат |
|---|---|
| `findByCountryOrderByNameAsc("USA")` | Frank Herbert, Joshua Bloch, Robert Martin |
| `findByNameContainingIgnoreCase("ER")` | Robert Martin, Frank Herbert |
| `existsByNameIgnoreCase("leo tolstoy")` | `true` |
| `existsByNameIgnoreCase("Leo")` | `false` |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*EntitiesTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*EntitiesTest"
```

Должно быть `passed 3 / 3`. Сравни с [эталоном](../solutions/src/main/java/course/ch08/library/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

Хочешь увидеть, какой SQL генерирует Hibernate? В [`application.yml`](../shared/src/main/resources/application.yml) раскомментируй строку `org.hibernate.SQL: debug` и запусти тесты: запросы появятся в отчёте о тестах (`build/reports/tests`).

## Что запомнить

| Задача | Как |
|---|---|
| класс ↔ таблица | `@Entity`, `@Table(name = "...")` |
| первичный ключ из базы | `@Id` + `@GeneratedValue(strategy = IDENTITY)` |
| другое имя колонки | `@Column(name = "...")` (обычно не нужно: camelCase → snake_case) |
| поле не хранится | `@Transient` |
| репозиторий | `interface X extends JpaRepository<Сущность, Long>` |
| запрос без SQL | метод `findBy...` с правильным именем |

## Почитать глубже (необязательно)

- Spring Guides — Accessing Data with JPA: https://spring.io/guides/gs/accessing-data-jpa
- Spring Data JPA Reference — Query Methods: https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
- Baeldung — Defining JPA Entities: https://www.baeldung.com/jpa-entities
