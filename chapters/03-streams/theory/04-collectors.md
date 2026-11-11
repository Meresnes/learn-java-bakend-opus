# Урок 4. Collectors: группировка и сборка результата

`toList()` — самый простой способ собрать результат стрима. Но часто нужен не список, а строка, словарь или группы. Для этого есть завершающая операция `collect` и набор готовых «сборщиков» в классе `Collectors`. В главе 02 ты группировал вручную через `computeIfAbsent`. Здесь то же самое делается одним вызовом. В уроке 7 шагов.

## Как проходить урок

- Код пишется в [`Collecting.java`](../exercises/src/main/java/course/ch03/Collecting.java). Место каждого шага отмечено комментарием `// ШАГ N`.
- Данные те же: каталог из шести книг в [`Fixtures.java`](../exercises/src/test/java/course/ch03/Fixtures.java).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`CollectingTest.java`](../exercises/src/test/java/course/ch03/CollectingTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай: [`solutions/.../Collecting.java`](../solutions/src/main/java/course/ch03/Collecting.java).

---

## Шаг 1. collect и joining

### Теория

Завершающая операция `collect` принимает **коллектор** — описание того, как собрать элементы в результат. Готовые коллекторы создаются статическими методами класса `Collectors`:

```java
String names = users.stream()
        .map(User::name)
        .collect(Collectors.joining(", "));       // "Ann, Bob, Kate"
```

`joining` склеивает строки стрима в одну. У него три варианта:

```java
Collectors.joining()                       // без разделителя
Collectors.joining(", ")                   // с разделителем
Collectors.joining(", ", "[", "]")         // с разделителем, началом и концом: "[Ann, Bob]"
```

Работает он только со стримом строк, поэтому перед ним обычно стоит `map`, который превращает объект в текст. Для пустого стрима результат — пустая строка.

### Задание

Найди в `Collecting.java` блок `// ШАГ 1` с методом `catalogLine`. Строку с `throw` можно удалить.

Метод превращает список книг в одну строку для краткого вывода. Каждая книга записывается как название и год в скобках: `Dune (1965)`. Книги разделяются точкой с запятой и пробелом. Порядок книг сохраняется. Для пустого списка результат — пустая строка.

Что должно получиться:

| Вход | Результат |
|---|---|
| Clean Code, Dune, Sapiens | `"Clean Code (2008); Dune (1965); Sapiens (2011)"` |
| только Dune | `"Dune (1965)"` |
| пустой список | `""` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step01*"
```

---

## Шаг 2. groupingBy

### Теория

`groupingBy` раскладывает элементы по группам. В него передаётся функция, которая для элемента возвращает ключ группы. Результат — словарь «ключ → список элементов»:

```java
Map<String, List<User>> byCity = users.stream()
        .collect(Collectors.groupingBy(User::city));
```

Сравни с главой 02, где то же самое занимало цикл с `computeIfAbsent`.

По умолчанию в группах лежат сами элементы. Вторым аргументом можно передать ещё один коллектор, который скажет, **что делать с элементами внутри каждой группы**. Его называют downstream-коллектором:

```java
Map<String, List<String>> namesByCity = users.stream()
        .collect(Collectors.groupingBy(
                User::city,                                        // ключ группы
                Collectors.mapping(User::name, Collectors.toList())  // что положить в группу
        ));
```

`Collectors.mapping(функция, коллектор)` сначала преобразует каждый элемент группы, а потом собирает результаты указанным коллектором. `Collectors.toList()` собирает в список.

В словаре будут только те ключи, для которых нашёлся хотя бы один элемент.

### Задание

Найди блок `// ШАГ 2` с методом `titlesByGenre`. Строку с `throw` можно удалить.

Метод группирует каталог по жанрам. Результат — словарь «жанр → названия книг этого жанра». Названия внутри жанра идут в порядке каталога. Жанров, в которых нет ни одной книги, в словаре быть не должно.

Что должно получиться:

| Жанр | Названия |
|---|---|
| `PROGRAMMING` | Clean Code, Effective Java, Clean Architecture |
| `FICTION` | Dune, Children of Dune |
| `SCIENCE` | Sapiens |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step02*"
```

---

## Шаг 3. Подсчёт в группах

### Теория

Downstream-коллектор может не собирать элементы, а **считать** по ним что-нибудь. Самый частый случай — количество:

```java
Map<String, Long> usersPerCity = users.stream()
        .collect(Collectors.groupingBy(User::city, Collectors.counting()));
```

Это аналог SQL-запроса `SELECT city, COUNT(*) FROM users GROUP BY city`. Обрати внимание на тип значения: `counting()` возвращает `Long`, а не `Integer`.

Другие «считающие» коллекторы:

| Коллектор | Что считает |
|---|---|
| `counting()` | количество |
| `summingInt(f)`, `summingLong(f)` | сумму |
| `averagingInt(f)`, `averagingDouble(f)` | среднее (результат `Double`) |
| `minBy(cmp)`, `maxBy(cmp)` | лучший элемент (результат `Optional`) |

### Задание

Найди блок `// ШАГ 3` с методом `countByAuthor`. Строку с `throw` можно удалить.

Метод считает, сколько книг каждого автора есть в каталоге. Результат — словарь «автор → количество книг». Для пустого каталога словарь пуст.

Что должно получиться:

| Автор | Количество |
|---|---|
| Robert Martin | 2 |
| Joshua Bloch | 1 |
| Frank Herbert | 2 |
| Yuval Harari | 1 |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step03*"
```

---

## Шаг 4. toMap и повторяющиеся ключи

### Теория

Когда каждому ключу соответствует **одно** значение, а не группа, используют `toMap`. Он принимает две функции: как из элемента получить ключ и как получить значение.

```java
Map<Long, String> nameById = users.stream()
        .collect(Collectors.toMap(User::id, User::name));
```

У `toMap` есть ловушка. Если у двух элементов окажется одинаковый ключ, он не перезапишет значение молча, а бросит `IllegalStateException: Duplicate key`. Это защита от тихой потери данных.

Когда повторы ключей ожидаемы, третьим аргументом передают функцию слияния. Она получает старое и новое значение и возвращает то, которое останется:

```java
Map<String, Integer> maxAgeByCity = users.stream()
        .collect(Collectors.toMap(
                User::city,
                User::age,
                (oldValue, newValue) -> Math.max(oldValue, newValue)));   // или просто Math::max
```

### Задание

Найди блок `// ШАГ 4` с методом `cheapestPriceByAuthor`. Строку с `throw` можно удалить.

Метод строит словарь «автор → цена его самой дешёвой книги». У автора может быть несколько книг, в словарь попадает наименьшая из их цен.

Что должно получиться:

| Автор | Цена |
|---|---|
| Robert Martin | 3500 (из 3500 и 3900) |
| Joshua Bloch | 4200 |
| Frank Herbert | 1500 |
| Yuval Harari | 2500 |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step04*"
```

---

## Шаг 5. partitioningBy

### Теория

Частный случай группировки — разделить элементы на две части по условию: подходят и не подходят. Для этого есть `partitioningBy`. Он принимает условие и возвращает словарь с ключами `true` и `false`:

```java
Map<Boolean, List<User>> parts = users.stream()
        .collect(Collectors.partitioningBy(user -> user.age() >= 18));

parts.get(true)       // совершеннолетние
parts.get(false)      // остальные
```

Отличие от `groupingBy` с таким же условием: в результате **всегда есть оба ключа**, даже если одна из частей пуста. Вызывающему коду не нужно проверять `null`.

Как и у `groupingBy`, вторым аргументом можно передать downstream-коллектор.

### Задание

Найди блок `// ШАГ 5` с методом `splitByPrice`. Строку с `throw` можно удалить.

Метод делит каталог на дорогие и дешёвые книги относительно пороговой цены. Результат — словарь, в котором по ключу `true` лежат названия книг с ценой **не меньше** порога, а по ключу `false` — названия остальных. Порядок названий как в каталоге. Оба ключа должны быть в словаре всегда.

Что должно получиться (порог 3500):

| Ключ | Названия |
|---|---|
| `true` | Clean Code, Effective Java, Clean Architecture |
| `false` | Dune, Sapiens, Children of Dune |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step05*"
```

---

## Шаг 6. Порядок ключей в результате

### Теория

`groupingBy` по умолчанию создаёт `HashMap`, а у него порядок ключей не определён (глава 02). Для отчёта это плохо: строки будут идти как попало.

У `groupingBy` есть вариант с тремя аргументами. Средний аргумент говорит, какой словарь создать:

```java
Map<String, Long> sorted = users.stream()
        .collect(Collectors.groupingBy(
                User::city,                 // ключ
                TreeMap::new,               // какой словарь создать
                Collectors.counting()));    // что считать в группе
```

`TreeMap::new` — ссылка на конструктор, то же самое, что `() -> new TreeMap<>()`. `TreeMap` держит ключи отсортированными.

Значения enum тоже умеют сравниваться: их естественный порядок — порядок объявления в enum.

### Задание

Найди блок `// ШАГ 6` с методом `averageRatingByGenre`. Строку с `throw` можно удалить.

Метод считает средний рейтинг книг в каждом жанре. Результат — словарь «жанр → средний рейтинг». Жанры в словаре идут в том порядке, в котором они объявлены в enum `Genre`. Жанров без книг в словаре нет.

Что должно получиться:

| Жанр (в таком порядке) | Средний рейтинг |
|---|---|
| `PROGRAMMING` | примерно `4.433` |
| `FICTION` | `4.1` |
| `SCIENCE` | `4.4` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step06*"
```

---

## Шаг 7 ★. Стрим по словарю

### Теория

Результат группировки — словарь, и с ним часто нужно работать дальше: найти самую большую группу, отсортировать группы по размеру. У словаря нет метода `stream()`, но он есть у набора его записей:

```java
map.entrySet().stream()        // стрим пар «ключ — значение»: Stream<Map.Entry<K, V>>
map.keySet().stream()          // стрим ключей
map.values().stream()          // стрим значений
```

Для сортировки записей есть готовые компараторы:

```java
Map.Entry.comparingByKey()      // по ключу
Map.Entry.comparingByValue()    // по значению
```

Когда их соединяют в цепочку с `reversed()` или `thenComparing`, компилятору иногда нужна подсказка о типах. Она пишется в угловых скобках перед именем метода:

```java
Map.Entry.<String, Long>comparingByValue().reversed()
```

Из записи ключ достаёт `Map.Entry::getKey`, значение — `Map.Entry::getValue`.

Получается типичный двухступенчатый отчёт: сначала сгруппировать и посчитать, потом выбрать нужное из результата.

### Задание

Найди блок `// ШАГ 7 ★` с методом `topAuthor`. Строку с `throw` можно удалить.

Метод возвращает автора, у которого в каталоге больше всего книг. Если таких авторов несколько, возвращается тот, чьё имя раньше по алфавиту. Для пустого каталога результат пуст.

Что должно получиться:

| Вход | Результат |
|---|---|
| каталог из шести книг | `Optional` с `"Frank Herbert"` (у него и у Robert Martin по 2 книги) |
| Sapiens, Clean Code, Clean Architecture | `Optional` с `"Robert Martin"` |
| пустой список | пустой `Optional` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest.step07*"
```

---

## Урок пройден

```bash
./gradlew :ch03-streams:test --tests "*CollectingTest"
```

Должно быть `passed 7 / 7`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch03/Collecting.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Нужно получить | Коллектор |
|---|---|
| строку | `joining(", ")` |
| `Map<K, List<T>>` | `groupingBy(key)` |
| `Map<K, List<R>>` | `groupingBy(key, mapping(f, toList()))` |
| `Map<K, Long>` — количество | `groupingBy(key, counting())` |
| `Map<K, Double>` — среднее | `groupingBy(key, averagingDouble(f))` |
| отсортированные ключи | `groupingBy(key, TreeMap::new, ...)` |
| `Map<K, V>` — одно значение на ключ | `toMap(key, value)`, при повторах ключей `toMap(key, value, merge)` |
| две части по условию | `partitioningBy(condition)` |

Соответствие с SQL: `groupingBy` — это `GROUP BY`, downstream-коллектор — агрегатная функция (`COUNT`, `AVG`, `MIN`).

## Почитать глубже (необязательно)

- Dev.java — Using a Collector as a Terminal Operation: https://dev.java/learn/api/streams/using-collectors/
- Baeldung — Guide to Java Collectors: https://www.baeldung.com/java-8-collectors
- Baeldung — Guide to Java groupingBy Collector: https://www.baeldung.com/java-groupingby-collector
