# Глава 03. Лямбды и Stream API

**Время:** ~10 часов · **Модуль Gradle:** `:ch03-streams`

## Цели главы

- Понимать, что такое функциональный интерфейс, и свободно писать лямбды и ссылки на методы.
- Обрабатывать коллекции цепочками Stream API вместо циклов.
- Считать итоги: суммы, средние, максимумы.
- Группировать данные и собирать словари через `Collectors`.
- Работать с датами `java.time` и разбирать данные из строк.

Домен главы — каталог книг и выдачи читателям. В главе 02 похожие задачи решались циклами. Сравни, насколько короче они становятся.

## Уроки

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

| # | Урок (теория и задания по шагам) | Файл с кодом | Тесты |
|---|---|---|---|
| 1 | [Лямбды и функциональные интерфейсы](theory/01-lambdas.md) | [`Lambdas.java`](exercises/src/main/java/course/ch03/Lambdas.java) | `LambdasTest` |
| 2 | [Основы Stream API](theory/02-stream-basics.md) | [`StreamBasics.java`](exercises/src/main/java/course/ch03/StreamBasics.java) | `StreamBasicsTest` |
| 3 | [Итоговые значения](theory/03-reduction.md) | [`StreamMath.java`](exercises/src/main/java/course/ch03/StreamMath.java) | `StreamMathTest` |
| 4 | [Collectors: группировка](theory/04-collectors.md) | [`Collecting.java`](exercises/src/main/java/course/ch03/Collecting.java) | `CollectingTest` |
| 5 | [Даты и разбор строк](theory/05-dates-and-parsing.md) | [`LoanReports.java`](exercises/src/main/java/course/ch03/LoanReports.java) | `LoanReportsTest` |

Готовые классы (`Book`, `Genre`, `Loan`, `PriceStats`) лежат в [`shared/`](shared/src/main/java/course/ch03/). Тестовые данные — в [`Fixtures.java`](exercises/src/test/java/course/ch03/Fixtures.java).

```bash
./gradlew :ch03-streams:test
./gradlew :ch03-streams:test --tests "*CollectingTest"
./gradlew :ch03-streams:test -Psolutions
```

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Что такое функциональный интерфейс и как он связан с лямбдой?
   <details><summary>Ответ</summary>Интерфейс с одним абстрактным методом. Лямбда — короткая запись его реализации. Тип лямбды всегда является таким интерфейсом (<code>Predicate</code>, <code>Function</code>, <code>Comparator</code>...), а вызывается она через метод интерфейса.</details>
2. Почему `int count = 0; list.forEach(x -> count++);` не компилируется?
   <details><summary>Ответ</summary>Лямбда может только читать локальные переменные, которые не меняются после присваивания. Изменяемое состояние кладут в объект (<code>AtomicInteger</code>), а для подсчёта лучше использовать операцию стрима <code>count()</code>.</details>
3. Что произойдёт, если написать цепочку `list.stream().filter(...).map(...)` без завершающей операции?
   <details><summary>Ответ</summary>Ничего: промежуточные операции ленивые и выполняются только тогда, когда вызвана завершающая (<code>toList</code>, <code>count</code>, <code>collect</code>...).</details>
4. Чем `map` отличается от `flatMap`?
   <details><summary>Ответ</summary><code>map</code> превращает один элемент в один. <code>flatMap</code> превращает один элемент в стрим из нескольких и склеивает все стримы в один поток. Нужен, когда у элемента есть вложенная коллекция.</details>
5. Почему `average()` возвращает `OptionalDouble`, а `sum()` — обычное число?
   <details><summary>Ответ</summary>Сумма пустого набора определена и равна нулю. Среднее пустого набора не определено: делить не на что.</details>
6. Что случится при `Collectors.toMap(Book::author, Book::title)`, если у автора две книги?
   <details><summary>Ответ</summary><code>IllegalStateException: Duplicate key</code>. Нужно либо передать третьим аргументом функцию слияния, либо использовать <code>groupingBy</code>, если нужны все книги автора.</details>
7. Чем `partitioningBy` отличается от `groupingBy` с тем же условием?
   <details><summary>Ответ</summary><code>partitioningBy</code> всегда возвращает оба ключа, <code>true</code> и <code>false</code>, даже если одна из частей пуста. У <code>groupingBy</code> ключа без элементов в словаре не будет.</details>
