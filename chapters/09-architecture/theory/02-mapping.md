# Урок 2. Маппинг: из сущности в DTO и обратно

Раз сущности и DTO — разные классы, данные между ними нужно перекладывать. В маленьком проекте это пара методов, в большом — сотни строк однообразного кода `dto.setX(entity.getX())`. В этом уроке 3 шага: ты пишешь маппер вручную, а потом то же самое делаешь с библиотекой **MapStruct**, которая генерирует этот код за тебя.

## Как проходить урок

- Код: [`BookMapper.java`](../exercises/src/main/java/course/ch09/mapping/BookMapper.java) (шаг 1) и [`BookStructMapper.java`](../exercises/src/main/java/course/ch09/mapping/BookStructMapper.java) (шаги 2–3).
- Готовые классы в [`shared/.../mapping/`](../shared/src/main/java/course/ch09/mapping/): `Book` и `Author` в стиле JPA-сущностей (геттеры, сеттеры, конструктор без параметров), record `BookResponse(id, title, authorName, price, year)` и record `BookPatch(title, priceCents, year)`.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`MappingTest.java`](../exercises/src/test/java/course/ch09/MappingTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../mapping/`](../solutions/src/main/java/course/ch09/mapping/).

---

## Шаг 1. Маппер вручную

### Теория

Маппер — отдельный класс, единственная задача которого — превращать объекты одного вида в другой. Так перекладывание не размазано по сервисам и не попадает в сущности (урок 1, шаг 3).

```java
public final class CustomerMapper {

    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getCity().getName());
    }

    private CustomerMapper() { }
}
```

На что обратить внимание:

- **Форма ответа отличается от сущности.** Вложенный объект может превратиться в одну строку (`authorName` вместо объекта `Author`), копейки — в строку с рублями.
- **Служебные поля не переносятся.** У книги есть `internalNote`, но в DTO её нет, и маппер её не трогает.
- **Связи могут быть пустыми.** Если автор неизвестен, обращение `book.getAuthor().getName()` упадёт с `NullPointerException`.

### Задание

Открой `BookMapper.java`, найди два блока `// ШАГ 1`.

- `toResponse` превращает книгу в `BookResponse`: идентификатор, название, имя автора, цена строкой в рублях с двумя знаками после точки, год. Если автор не указан, имя автора в ответе пустое (`null`).
- `toResponses` превращает список книг в список DTO в том же порядке.

Что должно получиться:

| Книга | `BookResponse` |
|---|---|
| Dune, Frank Herbert, 1500 коп., 1965 | `(3, "Dune", "Frank Herbert", "15.00", 1965)` |
| Clean Code, 3505 коп. | цена `"35.05"` |
| книга без автора | `authorName` равен `null` |

### Проверка

```bash
./gradlew :ch09-architecture:test --tests "*MappingTest.step01*"
```

---

## Шаг 2. MapStruct

### Теория

**MapStruct** генерирует мапперы **во время компиляции**. Ты пишешь интерфейс с методами, а процессор аннотаций при сборке создаёт класс-реализацию с обычным Java-кодом перекладывания. Никакой магии во время работы программы: сгенерированный код можно открыть и прочитать в `build/generated/sources/annotationProcessor`.

Библиотека и её процессор подключены в [`build.gradle.kts`](../build.gradle.kts) главы: обрати внимание на зависимость `annotationProcessor`.

```java
@Mapper
public interface CustomerStructMapper {

    @Mapping(target = "cityName", source = "city.name")            // вложенное свойство
    @Mapping(target = "balance", source = "balanceCents", qualifiedByName = "rubles")
    CustomerResponse toResponse(Customer customer);

    List<CustomerResponse> toResponses(List<Customer> customers);   // для списка — само, через метод выше

    @Named("rubles")                                                // своё преобразование значения
    default String rubles(long cents) {
        return BigDecimal.valueOf(cents, 2).toPlainString();
    }
}
```

Как MapStruct сопоставляет поля:

- **одинаковые имена** переносятся автоматически (`id` → `id`, `title` → `title`);
- **разные имена** и вложенные свойства описываются `@Mapping(target = ..., source = ...)`. Путь через точку (`author.name`) MapStruct сам проверяет на `null`;
- **преобразование значения**, которого MapStruct не знает (копейки → строка с рублями), пишется default-методом. Метод помечают `@Named`, а в `@Mapping` ссылаются на него через `qualifiedByName`;
- record в качестве результата поддерживается: MapStruct вызовет его конструктор.

Ошибка в имени поля — ошибка **компиляции**, а не сбой в работе. Настройка `@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)` превращает в ошибку компиляции и забытые поля: если у DTO появилось новое поле, а маппер о нём не знает, сборка упадёт.

Реализацию получают так: `Mappers.getMapper(CustomerStructMapper.class)`. В Spring-проекте пишут `@Mapper(componentModel = "spring")`, и маппер становится обычным бином, который внедряется через конструктор.

### Задание

Открой `BookStructMapper.java`. Сделай его маппером MapStruct, который делает то же, что ручной маппер из шага 1:

- `toResponse` — книга → `BookResponse` (имя автора, цена строкой в рублях);
- `toResponses` — список книг → список DTO.

Если имя поля DTO забыто в описании, сборка должна падать, а не молча оставлять поле пустым.

Что должно получиться:

| Код | Результат |
|---|---|
| `Mappers.getMapper(BookStructMapper.class).toResponse(dune)` | `(3, "Dune", "Frank Herbert", "15.00", 1965)` |
| `toResponses([dune, cleanCode])` | цены `"15.00"`, `"35.05"` |
| книга без автора | `authorName` равен `null` |

Пока реализация не сгенерирована, тест сообщает `Cannot find implementation for ...BookStructMapper`.

### Проверка

```bash
./gradlew :ch09-architecture:test --tests "*MappingTest.step02*"
```

---

## Шаг 3. Частичное изменение (PATCH)

### Теория

Запрос `PATCH` меняет только присланные поля: `{"priceCents": 1700}` должен поменять цену и не трогать название. В DTO такого запроса поля обёрточных типов (`Long`, `Integer`), и `null` означает «не менять».

MapStruct умеет обновлять **существующий** объект, а не создавать новый. Целевой объект помечается `@MappingTarget`, метод возвращает `void`:

```java
@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
@Mapping(target = "id", ignore = true)
void applyPatch(CustomerPatch patch, @MappingTarget Customer customer);
```

- `NullValuePropertyMappingStrategy.IGNORE` — пустые поля патча не затирают значения в объекте;
- `@Mapping(target = "...", ignore = true)` — явно сказать, что поле цели не заполняется. С настройкой из шага 2 (`ERROR`) без этого сборка упадёт: у сущности есть поля, которых нет в патче.

Для объекта, загруженного из базы внутри транзакции, это и есть весь `PATCH`: применить изменения, а сохранит их Hibernate (глава 08, dirty checking).

### Задание

Опиши метод `applyPatch` в `BookStructMapper.java`: он применяет `BookPatch` к существующей книге. Меняются только те поля, которые в патче заданы. Идентификатор, автор и служебная заметка книги не меняются никогда.

Что должно получиться (книга Dune, 1500, 1965):

| Патч | Книга после |
|---|---|
| `(null, 1700, null)` | Dune, 1700, 1965 |
| затем `("Dune (Deluxe)", null, 2019)` | Dune (Deluxe), 1700, 2019 |
| id, автор, заметка | без изменений |

### Проверка

```bash
./gradlew :ch09-architecture:test --tests "*MappingTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch09-architecture:test --tests "*MappingTest"
```

Должно быть `passed 3 / 3`. Загляни в сгенерированную реализацию в `chapters/09-architecture/build/generated/sources/annotationProcessor/java/main/` и сравни её со своим ручным маппером. Сравни своё решение с [эталоном](../solutions/src/main/java/course/ch09/mapping/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Вручную или MapStruct

| | Вручную | MapStruct |
|---|---|---|
| зависимости | нет | библиотека и процессор аннотаций |
| объём кода | растёт с числом полей | только расхождения |
| забытое поле | тихая ошибка | ошибка компиляции (с `ReportingPolicy.ERROR`) |
| сложная логика | естественно | через default-методы |

В небольших проектах достаточно ручных мапперов. В больших с десятками DTO MapStruct экономит много однообразного кода.

## Что запомнить

| Задача | MapStruct |
|---|---|
| интерфейс-маппер | `@Mapper` |
| другое имя или вложенное свойство | `@Mapping(target = "a", source = "b.c")` |
| своё преобразование | default-метод с `@Named` + `qualifiedByName` |
| не заполнять поле | `@Mapping(target = "x", ignore = true)` |
| забытые поля — ошибка | `@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)` |
| обновить существующий объект | параметр `@MappingTarget` |
| `null` не затирает | `@BeanMapping(nullValuePropertyMappingStrategy = IGNORE)` |
| маппер как бин Spring | `@Mapper(componentModel = "spring")` |

## Почитать глубже (необязательно)

- MapStruct Reference Guide: https://mapstruct.org/documentation/stable/reference/html/
- Baeldung — Quick Guide to MapStruct: https://www.baeldung.com/mapstruct
