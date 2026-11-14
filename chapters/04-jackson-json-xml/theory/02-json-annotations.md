# Урок 2. Аннотации Jackson: управляем видом JSON

Формат JSON редко совпадает с классом один в один. Клиент ждёт `full_name` вместо `fullName`, пароль нельзя отдавать наружу, дату нужно показать по-русски. В Jackson это настраивается **аннотациями** — пометками прямо в классе. В уроке 5 шагов, и в них почти нет обычного кода: ты добавляешь аннотации и смотришь, как меняется JSON.

## Как проходить урок

- Работаешь с двумя файлами: [`UserDto.java`](../exercises/src/main/java/course/ch04/UserDto.java) (шаги 1–4) и [`Role.java`](../exercises/src/main/java/course/ch04/Role.java) (шаг 5).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`JsonAnnotationsTest.java`](../exercises/src/test/java/course/ch04/JsonAnnotationsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай: [`UserDto.java`](../solutions/src/main/java/course/ch04/UserDto.java) и [`Role.java`](../solutions/src/main/java/course/ch04/Role.java).

## Что такое аннотация

Аннотация — метка с именем, которая начинается с символа `@` и ставится перед классом, полем, методом или параметром. Одну ты уже знаешь: `@Override`.

Сама по себе аннотация ничего не делает. Это информация, которую читает кто-то другой: компилятор, Jackson, Spring, Hibernate. Тот, кто читает, меняет своё поведение. Ближайшая аналогия из фронтенда — декораторы в TypeScript или атрибуты `data-*` в HTML.

У аннотации могут быть параметры: `@JsonProperty("full_name")`, `@JsonFormat(pattern = "dd.MM.yyyy")`.

Spring и JPA построены на аннотациях целиком, так что этот урок — ещё и знакомство со стилем, в котором написан весь современный бэкенд на Java.

`UserDto` в этом уроке — record. Аннотацию для отдельного компонента пишут прямо перед ним:

```java
public record Point(@JsonProperty("x_coord") int x, int y) { }
```

Слово DTO в названии означает Data Transfer Object: объект, единственная задача которого — переносить данные наружу или внутрь приложения.

---

## Шаг 1. Другое имя поля

### Теория

В Java поля принято называть в стиле `camelCase`, а во внешних API часто принят `snake_case`. Переименовывать поле в коде ради формата не нужно. Имя в JSON задаёт `@JsonProperty`:

```java
public record Product(@JsonProperty("unit_price") long unitPrice) { }
// {"unit_price": 990}
```

Аннотация действует в обе стороны: и при записи, и при чтении JSON используется указанное имя.

### Задание

Открой `UserDto.java`.

Полное имя пользователя должно называться в JSON `full_name`. Название компонента record в Java остаётся прежним.

Что должно получиться:

| Действие | Результат |
|---|---|
| запись пользователя с именем `Ann Lee` | в JSON есть `"full_name":"Ann Lee"`, ключа `fullName` нет |
| чтение `{"id":2,"full_name":"Bob Stone"}` | `fullName()` возвращает `"Bob Stone"` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest.step01*"
```

---

## Шаг 2. Поле, которое нельзя отдавать наружу

### Теория

Есть данные, которые не должны попадать в ответ API ни при каких условиях: пароль, его хеш, внутренние служебные поля.

Самый простой способ — `@JsonIgnore`: поле полностью исключается и из записи, и из чтения.

Но с паролем есть тонкость. Его нельзя **отдавать**, зато нужно **принимать**: при регистрации клиент присылает пароль в JSON. Для таких случаев у `@JsonProperty` есть параметр `access`:

| Значение | Запись в JSON | Чтение из JSON |
|---|---|---|
| `JsonProperty.Access.READ_ONLY` | да | нет |
| `JsonProperty.Access.WRITE_ONLY` | нет | да |

```java
@JsonProperty(access = JsonProperty.Access.READ_ONLY) Instant createdAt
```

Названия легко перепутать. Они даны с точки зрения **объекта**: `READ_ONLY` — значение объекта можно только прочитать (отдать наружу), `WRITE_ONLY` — в объект можно только записать (принять снаружи).

### Задание

Продолжаем в `UserDto.java`.

Пароль пользователя никогда не должен появляться в исходящем JSON. При этом из входящего JSON он должен читаться: так работает регистрация.

Что должно получиться:

| Действие | Результат |
|---|---|
| запись пользователя с паролем `secret` | ключа `password` в JSON нет |
| чтение `{"id":2,"password":"qwerty"}` | `password()` возвращает `"qwerty"` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest.step02*"
```

---

## Шаг 3. Пустые поля

### Теория

По умолчанию Jackson записывает все поля, включая пустые: `"phone":null`. В JS при `JSON.stringify` поля со значением `undefined` пропускаются, и фронтенд к этому привык. Кроме того, пустые поля раздувают ответ.

Правило включения полей задаёт `@JsonInclude`. Аннотацию ставят перед классом, и она действует на все его поля:

```java
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Product(String title, String description) { }
// description == null  →  {"title":"Pen"}
```

Другие полезные значения: `NON_EMPTY` (дополнительно пропускает пустые строки и пустые коллекции), `ALWAYS` (записывать всё, так по умолчанию).

### Задание

Продолжаем в `UserDto.java`.

Поля, значение которых не задано (`null`), не должны попадать в JSON. Правило касается всех полей пользователя.

Что должно получиться:

| Действие | Результат |
|---|---|
| запись пользователя без телефона | ключа `phone` в JSON нет |
| запись пользователя с телефоном, но без даты рождения | есть `phone`, нет `birthDate` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest.step03*"
```

---

## Шаг 4. Формат даты

### Теория

Готовый маппер главы пишет даты в формате ISO: `1990-05-07`. Это правильный выбор по умолчанию. Но иногда конкретное поле нужно в другом виде, например потому, что так требует внешняя система.

Формат одного поля задаёт `@JsonFormat` с шаблоном:

```java
@JsonFormat(pattern = "yyyy/MM/dd") LocalDate shippedOn
// "2026/01/05"
```

Буквы шаблона:

| Буквы | Значение | Пример |
|---|---|---|
| `yyyy` | год | `2026` |
| `MM` | месяц числом (заглавные буквы!) | `01` |
| `dd` | день месяца | `05` |
| `HH`, `mm`, `ss` | часы, минуты (строчные буквы!), секунды | `14:30:00` |

Самая частая ошибка — перепутать `MM` (месяц) и `mm` (минуты).

Шаблон действует в обе стороны: при чтении дата ожидается в том же формате.

### Задание

Продолжаем в `UserDto.java`.

Дата рождения в JSON должна записываться в привычном русском формате: день, месяц и год через точку, день и месяц двумя цифрами. В том же формате она должна читаться.

Что должно получиться:

| Действие | Результат |
|---|---|
| запись пользователя, родившегося 7 мая 1990 года | `"birthDate":"07.05.1990"` |
| чтение `{"id":2,"birthDate":"31.12.2001"}` | 31 декабря 2001 года |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest.step04*"
```

---

## Шаг 5. Enum в JSON

### Теория

По умолчанию enum записывается своим именем: `"ADMIN"`. Внешний формат часто требует другого: строчных букв, коротких кодов, чисел.

Управляют этим две аннотации внутри самого enum.

`@JsonValue` ставится на метод. Его результат и попадёт в JSON вместо имени:

```java
public enum Size {
    SMALL("s"), LARGE("l");

    private final String label;
    Size(String label) { this.label = label; }

    @JsonValue
    public String label() { return label; }       // SMALL → "s"
}
```

`@JsonCreator` ставится на статический метод, который по значению из JSON возвращает нужное значение enum. Jackson вызовет его при чтении:

```java
    @JsonCreator
    public static Size fromLabel(String label) { ... }     // "s" → SMALL
```

Если такой метод бросит исключение, Jackson сообщит об ошибке чтения. Для неизвестного значения принято бросать `IllegalArgumentException` (вспомни `fromCode` из главы 01).

Все значения enum возвращает `values()`.

### Задание

Открой `Role.java`. У каждой роли уже есть код: `admin` и `reader`.

1. В JSON роль должна записываться своим кодом, а не именем значения enum.
2. Найди блок `// ШАГ 5` с методом `fromCode`. Метод возвращает роль по её коду, регистр букв кода не важен. Для неизвестного кода он бросает `IllegalArgumentException`.
3. При чтении JSON роль должна определяться по коду через этот метод.

Что должно получиться:

| Действие | Результат |
|---|---|
| запись пользователя с ролью `ADMIN` | `"role":"admin"` |
| чтение `{"id":2,"role":"reader"}` | роль `READER` |
| чтение `{"id":2,"role":"Admin"}` | роль `ADMIN` |
| `Role.fromCode("boss")` | `IllegalArgumentException` |
| чтение `{"id":2,"role":"boss"}` | ошибка чтения (`JsonProcessingException`) |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest.step05*"
```

---

## Урок пройден

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonAnnotationsTest"
```

Должно быть `passed 6 / 6`. Сравни свой код с эталоном и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Аннотация |
|---|---|
| другое имя в JSON | `@JsonProperty("full_name")` |
| не записывать и не читать | `@JsonIgnore` |
| только принимать (пароль) | `@JsonProperty(access = WRITE_ONLY)` |
| только отдавать (служебные поля) | `@JsonProperty(access = READ_ONLY)` |
| не писать пустые поля | `@JsonInclude(NON_NULL)` перед классом |
| формат даты | `@JsonFormat(pattern = "dd.MM.yyyy")` |
| своё значение enum | `@JsonValue` и `@JsonCreator` |

## Почитать глубже (необязательно)

- Jackson Annotations — список аннотаций: https://github.com/FasterXML/jackson-annotations/wiki/Jackson-Annotations
- Baeldung — Jackson Annotation Examples: https://www.baeldung.com/jackson-annotations
- Baeldung — How To Serialize and Deserialize Enums with Jackson: https://www.baeldung.com/jackson-serialize-enums
