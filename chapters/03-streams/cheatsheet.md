# Шпаргалка · Глава 03

## Функциональные интерфейсы

| Интерфейс | Сигнатура в стиле TS | Метод |
|---|---|---|
| `Predicate<T>` | `(x: T) => boolean` | `test` |
| `Function<T, R>` | `(x: T) => R` | `apply` |
| `Supplier<T>` | `() => T` | `get` |
| `Consumer<T>` | `(x: T) => void` | `accept` |
| `BiFunction<A, B, R>` | `(a: A, b: B) => R` | `apply` |
| `Comparator<T>` | `(a: T, b: T) => number` | `compare` |

```java
x -> x * 2          (a, b) -> a + b          () -> 42
String::length      Book::title              TreeMap::new          Parser::parse
p1.and(p2)  p1.or(p2)  p1.negate()           f.andThen(g)
```

## Цепочка

```java
books.stream()                                   // источник
     .filter(b -> b.priceCents() < 3000)         // промежуточные
     .map(Book::title)
     .sorted()
     .toList();                                  // завершающая (одна)
```

## Промежуточные операции

```java
.filter(условие)        .map(функция)           .flatMap(x -> x.items().stream())
.sorted()               .sorted(компаратор)     .distinct()
.limit(n)               .skip(n)                .peek(x -> log(x))     // только для отладки
.mapToInt(f)  .mapToLong(f)  .mapToDouble(f)    .boxed()
```

## Завершающие операции

```java
.toList()                                   // неизменяемый список
.count()
.anyMatch(p)   .allMatch(p)   .noneMatch(p)
.findFirst()                                // Optional
.max(компаратор)   .min(компаратор)         // Optional
.reduce(0, (a, b) -> a + b)                 // значение
.reduce((a, b) -> ...)                      // Optional
.forEach(x -> ...)
.collect(коллектор)

// числовые стримы
.sum()   .average()   .min()   .max()   .summaryStatistics()
IntStream.range(0, n)    IntStream.rangeClosed(1, n)
```

## Collectors

```java
joining(", ")                                              // String
toList()   toSet()
groupingBy(Book::genre)                                    // Map<Genre, List<Book>>
groupingBy(Book::genre, counting())                        // Map<Genre, Long>
groupingBy(Book::genre, mapping(Book::title, toList()))    // Map<Genre, List<String>>
groupingBy(Book::genre, averagingDouble(Book::rating))     // Map<Genre, Double>
groupingBy(Book::genre, TreeMap::new, counting())          // отсортированные ключи
partitioningBy(b -> b.priceCents() >= 3000)                // Map<Boolean, List<Book>>
toMap(Book::title, Book::priceCents)                       // повтор ключа → исключение
toMap(Book::author, Book::priceCents, Math::min)           // с функцией слияния
```

## Стрим по словарю

```java
map.entrySet().stream()
   .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
   .map(Map.Entry::getKey)
   .findFirst();
```

## Даты

```java
LocalDate.of(2026, 1, 15)        LocalDate.parse("2026-01-15")
date.plusDays(7)                 date.isBefore(other)
ChronoUnit.DAYS.between(from, to)
YearMonth.from(date)
```

## Ловушки

| Ловушка | Правильно |
|---|---|
| стрим использован дважды → `IllegalStateException` | собрать в список и работать с ним |
| `toList()` и попытка `add` | `new ArrayList<>(stream.toList())` |
| `toMap` и повтор ключа | функция слияния или `groupingBy` |
| порядок ключей `groupingBy` случаен | `TreeMap::new` |
| `LocalDate.now()` внутри логики | дата параметром |
| изменение внешней переменной из лямбды | операции стрима или объект-счётчик |
