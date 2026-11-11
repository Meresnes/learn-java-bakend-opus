# Урок 2. Основы Stream API

Stream API — это `map`, `filter` и `reduce` из JS, только для коллекций Java. В главе 02 ты решал задачи циклами. Теперь те же задачи решаются цепочкой из двух-трёх вызовов. В уроке 6 шагов на каталоге книг.

## Как проходить урок

- Код пишется в [`StreamBasics.java`](../exercises/src/main/java/course/ch03/StreamBasics.java). Место каждого шага отмечено комментарием `// ШАГ N`.
- Данные — готовый record [`Book`](../shared/src/main/java/course/ch03/Book.java) с полями `title`, `author`, `year`, `genre`, `priceCents`, `rating`, `tags`. Тестовый каталог из шести книг лежит в [`Fixtures.java`](../exercises/src/test/java/course/ch03/Fixtures.java).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`StreamBasicsTest.java`](../exercises/src/test/java/course/ch03/StreamBasicsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. В этом уроке решай стримами, без циклов. Эталон на крайний случай: [`solutions/.../StreamBasics.java`](../solutions/src/main/java/course/ch03/StreamBasics.java).

---

## Шаг 1. Устройство стрима и map

### Теория

В JS методы массива вызывают прямо у массива: `users.map(u => u.name)`. В Java у списка таких методов нет. Сначала из коллекции получают **стрим**, потом вызывают операции, в конце собирают результат:

```java
List<String> names = users.stream()          // 1. источник
        .map(User::name)                      // 2. промежуточные операции (сколько угодно)
        .toList();                            // 3. завершающая операция (одна)
```

Три части есть у любой цепочки:

1. **Источник**: `collection.stream()`.
2. **Промежуточные операции** преобразуют поток элементов и возвращают новый стрим: `map`, `filter`, `sorted` и другие.
3. **Завершающая операция** выдаёт результат: список, число, `boolean`. Без неё цепочка вообще не выполнится.

`map` применяет функцию к каждому элементу. Тип элементов при этом может поменяться: из `Stream<User>` получается `Stream<String>`.

`toList()` собирает элементы в список. Этот список **неизменяемый**: добавить в него элемент нельзя.

Исходная коллекция при работе стрима не меняется.

### Задание

Найди в `StreamBasics.java` блок `// ШАГ 1` с методом `titles`. Строку с `throw` можно удалить.

Метод получает список книг и возвращает список их названий в том же порядке. Для пустого списка книг результат пуст.

Что должно получиться:

| Вход | Результат |
|---|---|
| каталог из шести книг | `["Clean Code", "Effective Java", "Dune", "Clean Architecture", "Sapiens", "Children of Dune"]` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step01*"
```

---

## Шаг 2. filter и sorted

### Теория

Промежуточные операции соединяются в цепочку, каждая получает результат предыдущей:

```java
users.stream()
        .filter(user -> user.age() >= 18)     // оставить подходящих под условие (Predicate)
        .map(User::name)                      // взять имена
        .sorted()                             // отсортировать в естественном порядке
        .toList();
```

- `filter(условие)` оставляет элементы, для которых условие истинно.
- `sorted()` без аргументов сортирует в естественном порядке: строки по алфавиту, числа по возрастанию. Работает для типов, которые умеют сравниваться (`Comparable`).

Порядок операций имеет значение. После `map(User::name)` в стриме уже строки, и обратиться к `user.age()` не получится. Поэтому фильтр по полям объекта ставят до `map`.

### Задание

Найди блок `// ШАГ 2` с методом `titlesCheaperThan`. Строку с `throw` можно удалить.

Метод получает каталог и цену в копейках. Он возвращает названия книг, которые стоят **дешевле** этой цены, отсортированные по алфавиту. Книга, цена которой равна переданной, в результат не входит.

Что должно получиться:

| Код | Результат |
|---|---|
| `titlesCheaperThan(books, 3000)` | `["Children of Dune", "Dune", "Sapiens"]` |
| `titlesCheaperThan(books, 1500)` | `[]` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step02*"
```

---

## Шаг 3. Сортировка по правилу и limit

### Теория

У `sorted` есть вариант с компаратором. Компараторы ты собирал в главе 02, здесь они используются без изменений:

```java
users.stream()
        .sorted(Comparator.comparing(User::name))
        .limit(10)                                // взять не больше 10 первых элементов
        .toList();
```

- `limit(n)` оставляет первые `n` элементов. Если элементов меньше, остаются все.
- `skip(n)` пропускает первые `n`. Пара `skip` и `limit` — это постраничный вывод.

Напоминание из главы 02: для дробных полей есть `Comparator.comparingDouble`, обратный порядок даёт `reversed()`, второй критерий — `thenComparing`. И ловушка: `reversed()` разворачивает всё, что стоит до него.

### Задание

Найди блок `// ШАГ 3` с методом `topRated`. Строку с `throw` можно удалить.

Метод возвращает `n` книг с самым высоким рейтингом, от лучшей к худшей. Если у книг одинаковый рейтинг, раньше идёт та, чьё название раньше по алфавиту. Если в каталоге меньше `n` книг, возвращаются все.

Что должно получиться:

| Код | Результат |
|---|---|
| `topRated(books, 3)` | Effective Java (4.7), Clean Code (4.4), Sapiens (4.4) |
| `topRated(books, 100)` | все шесть книг |
| `topRated(books, 0)` | `[]` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step03*"
```

---

## Шаг 4. flatMap и distinct

### Теория

У каждой книги есть список тегов. Если применить `map(Book::tags)`, получится стрим **списков**: `Stream<List<String>>`. Чтобы получить один общий стрим тегов, нужен `flatMap`. Он работает как `flatMap` в JS: превращает каждый элемент в несколько и склеивает всё в один поток.

```java
orders.stream()
        .flatMap(order -> order.items().stream())    // функция возвращает СТРИМ для каждого элемента
        .distinct()                                   // убрать повторы
        .toList();
```

- В `flatMap` передаётся функция, которая для элемента возвращает стрим. У списка это `list.stream()`.
- `distinct()` убирает одинаковые элементы (сравнивает через `equals`).

### Задание

Найди блок `// ШАГ 4` с методом `allTags`. Строку с `throw` можно удалить.

Метод собирает все теги, которые встречаются у книг каталога. Каждый тег входит в результат один раз, даже если он стоит у нескольких книг. Теги отсортированы по алфавиту.

Что должно получиться:

| Вход | Результат |
|---|---|
| каталог из шести книг | `["architecture", "classic", "craft", "history", "java", "scifi"]` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step04*"
```

---

## Шаг 5. Проверки и поиск

### Теория

Не всегда нужен список. Часть завершающих операций отвечает на вопрос или находит один элемент:

```java
users.stream().anyMatch(user -> user.age() < 18)     // есть ли хоть один? (some в JS)
users.stream().allMatch(user -> user.active())       // все ли? (every в JS)
users.stream().noneMatch(user -> user.banned())      // никто не подходит?
users.stream().count()                               // сколько элементов

users.stream()
        .filter(user -> user.role() == Role.ADMIN)
        .findFirst()                                 // первый элемент: Optional<User>
```

`findFirst` возвращает `Optional`, потому что стрим может оказаться пустым. Это аналог `find` в JS, который возвращает `undefined`.

Эти операции **ленивые**: они останавливаются, как только ответ известен. `anyMatch` не будет проверять остальные элементы после первого подходящего.

### Задание

Найди два блока `// ШАГ 5`. Строки с `throw` можно удалить.

1. **`hasBookBy`** отвечает, есть ли в каталоге хотя бы одна книга указанного автора. Имя автора сравнивается без учёта регистра.
2. **`firstOfGenre`** возвращает первую по порядку каталога книгу указанного жанра. Если книг такого жанра нет, результат пуст.

Что должно получиться:

| Код | Результат |
|---|---|
| `hasBookBy(books, "frank herbert")` | `true` |
| `hasBookBy(books, "Stephen King")` | `false` |
| `firstOfGenre(books, Genre.FICTION)` | `Optional` с книгой Dune |
| `firstOfGenre(books, Genre.HISTORY)` | пустой `Optional` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step05*"
```

---

## Шаг 6. Стрим одноразовый (исправляем баг)

### Теория

Стрим — не коллекция, а разовый «конвейер». После завершающей операции он израсходован. Повторная попытка использовать тот же стрим бросает `IllegalStateException`:

```java
Stream<User> adults = users.stream().filter(user -> user.age() >= 18);

long count = adults.count();                  // завершающая операция: стрим израсходован
List<User> list = adults.toList();            // IllegalStateException
```

В JS такой проблемы нет: `filter` возвращает обычный массив, с которым можно работать сколько угодно.

Отсюда практические правила:

- стрим не хранят в переменных и полях, цепочку пишут целиком;
- если результат нужен несколько раз, его один раз собирают в коллекцию и дальше работают с ней;
- для нового прохода из коллекции получают новый стрим.

### Задание

В этом шаге нужно исправить готовый код. Найди блок `// ШАГ 6` с методом `genreSummary`.

Метод строит короткую сводку по жанру: сколько в каталоге книг этого жанра и как они называются. Формат: `<количество> books: <названия через запятую и пробел>`. Сейчас метод падает с исключением при любом вызове. Запусти проверку, посмотри на ошибку и исправь метод.

Что должно получиться:

| Код | Результат |
|---|---|
| `genreSummary(books, Genre.PROGRAMMING)` | `"3 books: Clean Code, Effective Java, Clean Architecture"` |
| `genreSummary(books, Genre.HISTORY)` | `"0 books: "` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest.step06*"
```

---

## Урок пройден

```bash
./gradlew :ch03-streams:test --tests "*StreamBasicsTest"
```

Должно быть `passed 7 / 7`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch03/StreamBasics.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| JS | Java Stream |
|---|---|
| `arr.map(f)` | `.map(f)` |
| `arr.filter(p)` | `.filter(p)` |
| `arr.flatMap(f)` | `.flatMap(x -> f(x).stream())` |
| `arr.sort(cmp)` | `.sorted(cmp)` — исходный список не меняется |
| `arr.slice(0, n)` | `.limit(n)` |
| `[...new Set(arr)]` | `.distinct()` |
| `arr.some(p)` / `arr.every(p)` | `.anyMatch(p)` / `.allMatch(p)` |
| `arr.find(p)` | `.filter(p).findFirst()` → `Optional` |
| `arr.length` | `.count()` |

- Цепочка: источник → промежуточные операции → одна завершающая.
- Стрим одноразовый. `toList()` возвращает неизменяемый список.

## Почитать глубже (необязательно)

- Dev.java — The Stream API: https://dev.java/learn/api/streams/
- Baeldung — The Java 8 Stream API Tutorial: https://www.baeldung.com/java-8-streams
- Javadoc — Stream (Java 21): https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Stream.html
