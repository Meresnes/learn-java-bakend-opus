# Глава 02. Generics, коллекции, Comparator, Optional, утилиты

**Время:** ~8–10 часов · **Модуль Gradle:** `:ch02-collections-generics`

## Цели главы

- Читать и писать обобщённые классы и методы, понимать `? extends` / `? super` в сигнатурах Spring.
- Осознанно выбирать `List` / `Set` / `Map` и их реализации.
- Сортировать по нескольким критериям через `Comparator`-цепочки, реализовывать `Comparable`.
- Работать с `Optional` без `get()`: map / flatMap / orElse / orElseThrow.
- Знать утилиты JDK: `Objects`, `Arrays`, `Collections`, `String`.

В этой главе задачи решаются **циклами**. В главе 03 те же задачи решатся через Stream API в одну строку, и ты увидишь разницу.

## Уроки

| # | Урок (теория и задания по шагам) | Файлы с кодом | Тесты |
|---|---|---|---|
| 1 | [Generics](theory/01-generics.md) | [`generics/Page`, `GenericUtils`](exercises/src/main/java/course/ch02/generics/) | `GenericsTest` |
| 2 | [Коллекции](theory/02-collections.md) | [`collections/CollectionTasks`, `LruCache`](exercises/src/main/java/course/ch02/collections/) | `CollectionsTest` |
| 3 | [Comparable и Comparator](theory/03-comparators.md) | [`comparators/Sorting`, `Version`](exercises/src/main/java/course/ch02/comparators/) | `ComparatorsTest` |
| 4 | [Optional](theory/04-optional.md) | [`optional/UserDirectory`](exercises/src/main/java/course/ch02/optional/UserDirectory.java) | `OptionalTest` |
| 5 | [Утилиты JDK](theory/05-utilities.md) | [`utils/UtilityTasks`](exercises/src/main/java/course/ch02/utils/UtilityTasks.java) | `UtilitiesTest` |

Готовые классы (`Employee`, `User`) лежат в [`shared/`](shared/src/main/java/course/ch02/).

```bash
./gradlew :ch02-collections-generics:test
./gradlew :ch02-collections-generics:test --tests "*OptionalTest"
./gradlew :ch02-collections-generics:test -Psolutions
```

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Почему `List<Integer>` нельзя передать в метод, принимающий `List<Number>`?
   <details><summary>Ответ</summary>Иначе метод мог бы положить в него <code>Double</code>, и список целых сломался бы. Generics инвариантны. Для чтения используй <code>List&lt;? extends Number&gt;</code>.</details>
2. Чем `HashMap` отличается от `LinkedHashMap` и `TreeMap`?
   <details><summary>Ответ</summary><code>HashMap</code> не гарантирует порядок. <code>LinkedHashMap</code> хранит порядок вставки (или доступа). <code>TreeMap</code> сортирует ключи, и операции у него O(log n) вместо O(1).</details>
3. Что выведет `List<Integer> l = new ArrayList<>(List.of(10, 20, 30)); l.remove(1); System.out.println(l);`?
   <details><summary>Ответ</summary><code>[10, 30]</code>: <code>remove(int)</code> удаляет по индексу. Чтобы удалить значение 1, нужно <code>l.remove(Integer.valueOf(1))</code>.</details>
4. Почему `Comparator.comparing(A).thenComparing(B).reversed()` может дать неожиданный результат?
   <details><summary>Ответ</summary><code>reversed()</code> разворачивает всю цепочку, то есть и A, и B. Чтобы развернуть только A: <code>comparing(A).reversed().thenComparing(B)</code>.</details>
5. Когда `flatMap` вместо `map` у Optional?
   <details><summary>Ответ</summary>Когда функция сама возвращает <code>Optional</code> (например, <code>findById</code>). С <code>map</code> получился бы <code>Optional&lt;Optional&lt;T&gt;&gt;</code>.</details>
6. Что не так с `Arrays.asList(arr).add(x)`?
   <details><summary>Ответ</summary><code>Arrays.asList</code> возвращает список фиксированного размера поверх массива, поэтому <code>add</code> бросит <code>UnsupportedOperationException</code>. Нужен <code>new ArrayList&lt;&gt;(Arrays.asList(arr))</code>.</details>
