# Урок 2. Связи и запросы

В базе книга ссылается на автора внешним ключом `author_id`. В Java удобнее работать не с числом, а с объектом: `book.getAuthor().getName()`. JPA умеет описывать такие **связи** между сущностями. А когда запрос не выразить именем метода, его пишут на **JPQL** — языке запросов к сущностям. В уроке 4 шага.

## Как проходить урок

- Работаешь с файлами [`Book.java`](../exercises/src/main/java/course/ch08/library/Book.java), [`Author.java`](../exercises/src/main/java/course/ch08/library/Author.java) (поле `books`) и [`BookRepository.java`](../exercises/src/main/java/course/ch08/library/BookRepository.java).
- Готовые классы: enum `Genre` и record `GenreStats` в [`shared/`](../shared/src/main/java/course/ch08/library/).
- Урок опирается на сущность `Author` из урока 1.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`RelationsQueriesTest.java`](../exercises/src/test/java/course/ch08/RelationsQueriesTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../library/`](../solutions/src/main/java/course/ch08/library/).

---

## Шаг 1. Связь «многие к одному» и enum

### Теория

**Многие книги — один автор.** Со стороны книги это связь `@ManyToOne`: поле хранит объект автора, а в таблице — колонку с внешним ключом.

```java
@Entity
public class Order {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // у заказа ровно один клиент
    @JoinColumn(name = "customer_id")                       // колонка внешнего ключа
    private Customer customer;
}
```

**Ленивая загрузка.** `FetchType.LAZY` значит: при загрузке заказа клиент из базы **не** загружается. Вместо него в поле лежит заглушка (прокси), и запрос за клиентом уходит, только когда к нему обратятся: `order.getCustomer().getName()`. По умолчанию у `@ManyToOne` загрузка жадная (`EAGER`) — клиент загружается всегда, нужен он или нет. Правило хорошего тона: **все связи делать ленивыми**, а нужные данные загружать явно (урок 3, шаг 4).

Ленивая связь работает только внутри открытой транзакции. Обращение к незагруженному автору после её завершения закончится `LazyInitializationException`. Поэтому тест этого шага работает внутри транзакции.

**Обратная сторона: «один ко многим».** Со стороны автора те же данные выглядят как список книг:

```java
@OneToMany(mappedBy = "customer")      // связь уже описана в поле customer класса Order
private List<Order> orders = new ArrayList<>();
```

`mappedBy` говорит: внешний ключ хранится не здесь, а на другой стороне, в поле `customer` класса `Order`. Без `mappedBy` Hibernate решит, что это вторая, отдельная связь, и будет искать для неё отдельную таблицу.

**Enum в базе.** По умолчанию JPA хранит enum **номером** значения (0, 1, 2) — та самая ловушка `ordinal()` из главы 01. Добавишь значение в середину enum — все данные в базе станут неверными. Поэтому enum всегда хранят по имени:

```java
@Enumerated(EnumType.STRING)
private Status status;               // в базе: 'NEW', 'PAID'...
```

### Задание

1. Открой `Book.java`. Сделай класс сущностью, которая хранится в таблице `books`. Идентификатор выдаёт база. Жанр хранится в базе своим именем. Книга обязательно связана с автором через колонку `author_id`, и автор загружается лениво. Поле `copies` пока не трогай: оно из урока 3.
2. Открой `Author.java`. Поле `books` должно стать списком книг автора на обратной стороне той же связи, а не отдельным полем.

Колонки таблицы `books`: `id`, `title`, `genre`, `year`, `price_cents`, `author_id`.

Что должно получиться:

| Код (внутри транзакции) | Результат |
|---|---|
| `em.find(Book.class, 3L)` | Dune, жанр `FICTION`, 1965, 1500 |
| автор этой книги сразу после загрузки | ещё не загружен (заглушка) |
| `book.getAuthor().getName()` | Frank Herbert |
| книги автора 3 | Dune, Children of Dune |
| сохранить новую книгу жанра `FICTION` | в колонке `genre` строка `FICTION` |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest.step01*"
```

---

## Шаг 2. Запросы по вложенным свойствам

### Теория

Запросы по имени метода умеют ходить по связям. `findByCustomerCity` означает «заказы, у клиента которых город равен ...»: Spring Data сам сделает `JOIN` таблицы клиентов.

```java
List<Order> findByCustomerCityOrderByCreatedAtDesc(String city);
//                  Customer.City
```

Несколько критериев сортировки пишутся подряд: `OrderByPriceAscTitleAsc`.

### Задание

Открой `BookRepository.java`. Сделай его репозиторием для `Book` и замени три заглушки шага 2 настоящими методами (имена и параметры сохрани):

- `findByGenreOrderByTitle` — книги жанра по названию;
- `findByAuthorNameOrderByTitle` — книги автора с точно таким именем, по названию;
- `findByPriceCentsLessThanOrderByPriceCentsAscTitleAsc` — книги дешевле указанной цены, от дешёвых к дорогим, при равной цене по названию.

Что должно получиться:

| Код | Результат |
|---|---|
| `count()` | `6` |
| `findByGenreOrderByTitle(PROGRAMMING)` | Clean Architecture, Clean Code, Effective Java |
| `findByAuthorNameOrderByTitle("Frank Herbert")` | Children of Dune, Dune |
| `findByPriceCentsLessThan...(3000)` | Children of Dune, Dune, Sapiens |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest.step02*"
```

---

## Шаг 3. JPQL

### Теория

Когда запрос в имя метода не помещается (группировка, сложные условия, выборка части полей), его пишут явно аннотацией `@Query` на **JPQL**:

```java
@Query("select o from Order o where o.customer.city = :city and o.total > :min order by o.createdAt")
List<Order> bigOrdersFromCity(@Param("city") String city, @Param("min") long min);
```

JPQL похож на SQL, но работает **с сущностями и их полями**, а не с таблицами и колонками:

| SQL | JPQL |
|---|---|
| `FROM orders` | `from Order o` — имя класса |
| `price_cents` | `o.priceCents` — имя поля |
| `JOIN customers c ON c.id = o.customer_id` | `o.customer.city` — переход по связи |
| `?` | `:имя` + `@Param("имя")` |

Результатом может быть не только сущность. **Выражение-конструктор** собирает из выбранных значений готовый DTO:

```java
@Query("select new com.example.CityStats(c.city, count(c)) from Customer c group by c.city")
List<CityStats> cityStats();
```

В `new` указывается полное имя класса с пакетом. Типы значений должны подходить конструктору: `count(...)` возвращает `long`, `avg(...)` — `double`.

Если и JPQL не хватает, есть `@Query(value = "...", nativeQuery = true)` — обычный SQL. Но тогда запрос привязан к конкретной базе.

Запросы `@Query` тоже проверяются при старте: ошибка в JPQL не даст приложению запуститься.

### Задание

Замени две заглушки шага 3 запросами `@Query` на JPQL:

- `booksOfCountry` — книги авторов из указанной страны, по названию;
- `genreStats` — сводка по жанрам в виде `GenreStats`: жанр, число книг, средняя цена. Только жанры, в которых есть книги; по порядку жанров.

Что должно получиться:

| Код | Результат |
|---|---|
| `booksOfCountry("USA")` | Children of Dune, Clean Architecture, Clean Code, Dune, Effective Java |
| `booksOfCountry("Russia")` | пусто |
| `genreStats()` | FICTION (2 книги, 1500), PROGRAMMING (3 книги, ≈3866.67), SCIENCE (1 книга, 2500) |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest.step03*"
```

---

## Шаг 4. Постраничный вывод

### Теория

Отдавать клиенту всю таблицу нельзя: в ней могут быть миллионы строк. Списки отдают страницами. Spring Data делает это одним параметром:

```java
Page<Order> findByStatus(Status status, Pageable pageable);
```

```java
Page<Order> page = orders.findByStatus(Status.NEW, PageRequest.of(0, 20, Sort.by("createdAt").descending()));
page.getContent();          // заказы этой страницы
page.getTotalElements();    // всего заказов
page.getTotalPages();       // всего страниц
page.hasNext();             // есть ли следующая
```

- `PageRequest.of(номер, размер, сортировка)` — номер страницы считается с нуля.
- `Page` знает общее число элементов: для этого Spring Data выполняет второй запрос `count(*)`.
- Если общее число не нужно (бесконечная лента), берут `Slice` вместо `Page`: он дешевле.

Это та самая `Page<T>` из главы 02, только настоящая. В REST API её параметры обычно приходят из запроса: `GET /api/books?page=0&size=20&sort=title`.

### Задание

Замени заглушку шага 4 методом, который возвращает книги указанного жанра постранично: номер страницы, её размер и сортировку задаёт параметр `Pageable`.

Что должно получиться (жанр `PROGRAMMING`, по 2 на странице, по названию):

| Страница | Содержимое | Свойства |
|---|---|---|
| 0 | Clean Architecture, Clean Code | всего 3 книги, 2 страницы, есть следующая |
| 1 | Effective Java | следующей нет |

### Проверка

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest.step04*"
```

---

## Урок пройден

```bash
./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest"
```

Должно быть `passed 4 / 4`. Сравни с [эталоном](../solutions/src/main/java/course/ch08/library/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| ссылка на другую сущность | `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name = "x_id")` |
| список на обратной стороне | `@OneToMany(mappedBy = "поле")` |
| enum в базе | `@Enumerated(EnumType.STRING)` |
| запрос по связи | `findByAuthorName...` или `b.author.name` в JPQL |
| свой запрос | `@Query("select ... from Сущность ...")` + `@Param` |
| DTO из запроса | `select new полное.ИмяКласса(...)` |
| страницы | параметр `Pageable`, результат `Page<T>` |

Другие виды связей: `@OneToOne` (паспорт ↔ человек) и `@ManyToMany` (книги ↔ теги, через таблицу-связку). Они устроены по тем же принципам; в итоговом проекте встретится `@ManyToMany`.

## Почитать глубже (необязательно)

- Spring Data JPA Reference — Using @Query: https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html#jpa.query-methods.at-query
- Baeldung — Hibernate One to Many Annotation Tutorial: https://www.baeldung.com/hibernate-one-to-many
- Baeldung — Pagination and Sorting using Spring Data JPA: https://www.baeldung.com/spring-data-jpa-pagination-sorting
- Vlad Mihalcea — The best way to map a @OneToMany relationship: https://vladmihalcea.com/the-best-way-to-map-a-onetomany-association-with-jpa-and-hibernate/
