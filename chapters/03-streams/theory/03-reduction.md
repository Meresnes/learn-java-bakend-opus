# Урок 3. Итоговые значения: суммы, средние, максимумы

Отчёты, статистика, итоги по заказу — всё это сводится к одной задаче: получить из набора элементов **одно значение**. В JS для этого есть `reduce`. В Java он тоже есть, но для типовых случаев есть готовые короткие операции. В уроке 6 шагов.

## Как проходить урок

- Код пишется в [`StreamMath.java`](../exercises/src/main/java/course/ch03/StreamMath.java). Место каждого шага отмечено комментарием `// ШАГ N`.
- Данные те же: каталог из шести книг в [`Fixtures.java`](../exercises/src/test/java/course/ch03/Fixtures.java).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`StreamMathTest.java`](../exercises/src/test/java/course/ch03/StreamMathTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай: [`solutions/.../StreamMath.java`](../solutions/src/main/java/course/ch03/StreamMath.java).

---

## Шаг 1. Числовые стримы и сумма

### Теория

У обычного стрима `Stream<Book>` нет метода `sum`: он не знает, что его элементы — числа. Для чисел есть три специальных стрима: `IntStream`, `LongStream`, `DoubleStream`. В них попадают через `mapToInt`, `mapToLong`, `mapToDouble`:

```java
int totalAge = users.stream()
        .mapToInt(User::age)       // Stream<User> → IntStream
        .sum();                    // у числового стрима есть sum, average, min, max
```

Тип выбирается по типу поля: `int` → `mapToInt`, `long` → `mapToLong`, `double` → `mapToDouble`.

Сумма пустого стрима равна нулю, отдельно этот случай обрабатывать не нужно.

### Задание

Найди в `StreamMath.java` блок `// ШАГ 1` с методом `totalPrice`. Строку с `throw` можно удалить.

Метод возвращает суммарную стоимость всех книг списка в копейках. Для пустого списка это ноль.

Что должно получиться:

| Код | Результат |
|---|---|
| `totalPrice(books)` | `17100` |
| `totalPrice(List.of())` | `0` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest.step01*"
```

---

## Шаг 2. Среднее и «значения может не быть»

### Теория

С суммой всё просто: у пустого набора она равна нулю. А чему равно **среднее** пустого набора? Ничему: делить не на что. Поэтому `average()` возвращает не число, а `OptionalDouble` — тот же `Optional`, только для примитива `double`:

```java
OptionalDouble avg = users.stream()
        .mapToInt(User::age)
        .average();

avg.orElse(0.0)            // значение или запасной вариант
avg.isPresent()            // есть ли значение
```

То же самое с `min()` и `max()` числовых стримов: они возвращают `OptionalInt`, `OptionalLong` или `OptionalDouble`.

Что возвращать, когда среднего нет, — решение предметной области. В отчётах обычно показывают ноль.

### Задание

Найди блок `// ШАГ 2` с методом `averageRating`. Строку с `throw` можно удалить.

Метод возвращает средний рейтинг книг списка. Если книг нет, метод возвращает `0.0`.

Что должно получиться:

| Код | Результат |
|---|---|
| `averageRating(books)` | примерно `4.3167` (25.9 / 6) |
| `averageRating(List.of())` | `0.0` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest.step02*"
```

---

## Шаг 3. Лучший элемент по правилу

### Теория

Часто нужно не число, а **сам объект** с наибольшим или наименьшим значением поля. У обычного стрима для этого есть `max` и `min` с компаратором:

```java
Optional<User> oldest = users.stream()
        .max(Comparator.comparingInt(User::age));
```

Результат — `Optional`, потому что в пустом стриме лучшего элемента нет.

Не путай с числовым вариантом: `users.stream().mapToInt(User::age).max()` вернёт только **возраст**, а не пользователя.

### Задание

Найди блок `// ШАГ 3` с методом `mostExpensive`. Строку с `throw` можно удалить.

Метод возвращает самую дорогую книгу списка. Если список пуст, результат пуст.

Что должно получиться:

| Код | Результат |
|---|---|
| `mostExpensive(books)` | `Optional` с книгой Effective Java (4200) |
| `mostExpensive(List.of())` | пустой `Optional` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest.step03*"
```

---

## Шаг 4. Стрим без коллекции

### Теория

Источником стрима может быть не только коллекция. Числовой диапазон заменяет цикл со счётчиком:

```java
IntStream.range(0, 5)            // 0, 1, 2, 3, 4      — конец не включается
IntStream.rangeClosed(1, 5)      // 1, 2, 3, 4, 5      — конец включается
```

У `IntStream` метод `map` оставляет числа числами (это всё ещё `IntStream`). Чтобы получить из него список, примитивы нужно сначала упаковать в объекты `Integer`:

```java
List<Integer> evens = IntStream.rangeClosed(1, 5)
        .map(i -> i * 2)         // всё ещё IntStream
        .boxed()                 // IntStream → Stream<Integer>
        .toList();               // [2, 4, 6, 8, 10]
```

Ещё полезные источники: `Stream.of("a", "b")`, `Arrays.stream(array)`, `text.lines()`.

### Задание

Найди блок `// ШАГ 4` с методом `squaresUpTo`. Строку с `throw` можно удалить.

Метод возвращает список квадратов целых чисел от 1 до `n` включительно, по возрастанию. Для `n`, равного нулю, список пуст.

Что должно получиться:

| Код | Результат |
|---|---|
| `squaresUpTo(4)` | `[1, 4, 9, 16]` |
| `squaresUpTo(0)` | `[]` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest.step04*"
```

---

## Шаг 5. reduce

### Теория

`reduce` — общая операция свёртки, из которой можно получить и сумму, и максимум, и что угодно ещё. Она берёт функцию от двух аргументов: накопленный результат и очередной элемент.

У неё две формы:

```java
// 1. С начальным значением: результат есть всегда
int total = numbers.stream()
        .reduce(0, (sum, n) -> sum + n);

// 2. Без начального значения: результат Optional, потому что стрим может быть пуст
Optional<Integer> biggest = numbers.stream()
        .reduce((best, n) -> n > best ? n : best);
```

Во второй форме первый элемент стрима становится стартовым значением накопителя, а функция вызывается начиная со второго.

В JS это `numbers.reduce((best, n) => ...)`. Отличие: на пустом массиве JS бросает ошибку, а Java возвращает пустой `Optional`.

На практике `reduce` нужен редко: для суммы, среднего, максимума и группировки есть готовые операции. Но понимать его стоит.

### Задание

Найди блок `// ШАГ 5` с методом `longestTitle`. Строку с `throw` можно удалить.

Метод возвращает самое длинное название книги в списке. Если самых длинных названий несколько, возвращается то, что стоит в списке раньше. Для пустого списка результат пуст.

Реши этот шаг через `reduce`: он здесь для тренировки.

Что должно получиться:

| Код | Результат |
|---|---|
| `longestTitle(books)` | `Optional` с `"Clean Architecture"` |
| книги `"Clean Code"` и `"Tidy First"` (по 10 символов) | `Optional` с `"Clean Code"` |
| `longestTitle(List.of())` | пустой `Optional` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest.step05*"
```

---

## Шаг 6 ★. Вся статистика за один проход

### Теория

Если нужны сразу минимум, максимум и среднее, не обязательно проходить по данным три раза. У числовых стримов есть завершающая операция `summaryStatistics()`. Она возвращает объект, в котором посчитано всё сразу:

```java
IntSummaryStatistics stats = users.stream()
        .mapToInt(User::age)
        .summaryStatistics();

stats.getMin();  stats.getMax();  stats.getAverage();  stats.getSum();  stats.getCount();
```

Для `LongStream` это `LongSummaryStatistics`, для `DoubleStream` — `DoubleSummaryStatistics`.

У пустого стрима статистика содержит «технические» значения: минимум равен самому большому возможному числу, максимум — самому маленькому. Показывать такое пользователю нельзя, пустой случай нужно обработать отдельно.

Результат шага возвращается в готовом record [`PriceStats`](../shared/src/main/java/course/ch03/PriceStats.java) с полями `min`, `max`, `average`.

### Задание

Найди блок `// ШАГ 6 ★` с методом `priceStats`. Строку с `throw` можно удалить.

Метод возвращает сводку по ценам каталога: минимальная цена, максимальная цена и средняя цена. Для пустого каталога все три значения равны нулю.

Что должно получиться:

| Код | Результат |
|---|---|
| `priceStats(books)` | минимум `1500`, максимум `4200`, среднее `2850.0` |
| `priceStats(List.of())` | `new PriceStats(0, 0, 0.0)` |

### Проверка

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest.step06*"
```

---

## Урок пройден

```bash
./gradlew :ch03-streams:test --tests "*StreamMathTest"
```

Должно быть `passed 6 / 6`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch03/StreamMath.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Нужно | Операция | Результат |
|---|---|---|
| сумма | `mapToLong(...).sum()` | число, для пустого `0` |
| среднее | `mapToDouble(...).average()` | `OptionalDouble` |
| объект с максимальным полем | `max(Comparator.comparing...)` | `Optional<T>` |
| количество | `count()` | `long` |
| числа от a до b | `IntStream.rangeClosed(a, b)` | `IntStream` |
| список из числового стрима | `.boxed().toList()` | `List<Integer>` |
| своя свёртка | `reduce(...)` | значение или `Optional` |
| минимум, максимум и среднее сразу | `summaryStatistics()` | объект статистики |

## Почитать глубже (необязательно)

- Dev.java — Reducing a Stream: https://dev.java/learn/api/streams/reducing/
- Baeldung — Guide to Stream.reduce(): https://www.baeldung.com/java-stream-reduce
- Baeldung — Primitive Type Streams: https://www.baeldung.com/java-8-primitive-streams
