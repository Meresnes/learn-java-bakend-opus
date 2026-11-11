# Шпаргалка · Глава 02

## Generics

```java
class Box<T> { T value; }
record Page<T>(List<T> content, ...) { <R> Page<R> map(Function<? super T, ? extends R> f) {...} }
static <T> T first(List<T> l) {...}
static <T extends Comparable<T>> T max(Collection<T> c) {...}
double sum(Collection<? extends Number> c)     // читаем  (Producer Extends)
void fill(List<? super Integer> target)        // пишем   (Consumer Super)
```

## Какую коллекцию взять

| Нужно | Реализация |
|---|---|
| список | `ArrayList` |
| уникальные / быстрый contains | `HashSet` |
| уникальные + порядок вставки | `LinkedHashSet` |
| отсортированные | `TreeSet` / `TreeMap` |
| словарь | `HashMap` (порядок не гарантирован!) |
| стек / очередь | `ArrayDeque` |
| константа | `List.of`, `Set.of`, `Map.of` |

## Map-приёмы

```java
m.getOrDefault(k, 0);
m.merge(k, 1, Integer::sum);                              // счётчик
m.computeIfAbsent(k, x -> new ArrayList<>()).add(v);      // группировка
for (var e : m.entrySet()) { e.getKey(); e.getValue(); }
list.removeIf(String::isBlank);                           // удаление без CME
set.retainAll(other);                                     // пересечение (меняет set!)
```

## Comparator

```java
Comparator.comparing(Employee::name)
Comparator.comparingLong(Employee::salary).reversed().thenComparing(Employee::name)
Comparator.comparing(Employee::department, Comparator.nullsLast(Comparator.naturalOrder()))
var copy = new ArrayList<>(list); copy.sort(cmp);         // не трогаем исходный
Integer.compare(a, b)                                     // вместо a - b
```

## Optional

```java
Optional.ofNullable(map.get(id))
opt.map(User::email).filter(e -> !e.isBlank()).orElse("n/a")
opt.flatMap(this::findById)                               // функция возвращает Optional
opt.orElseThrow(() -> new NotFoundException(id))
opt.orElseGet(() -> expensive())                          // лениво
opt.ifPresent(u -> ...)
// ❌ opt.get()   ❌ Optional в полях и параметрах   ❌ return null вместо Optional
```

## Утилиты

```java
Objects.requireNonNull(x, "x must not be null");
Objects.requireNonNullElse(x, "default");
Objects.equals(a, b);  Objects.hash(a, b);
Arrays.copyOf(arr, n);  Arrays.sort(arr);  Arrays.toString(arr);
new ArrayList<>(Arrays.asList(arr))                       // изменяемый список из массива
Collections.frequency(c, x);  Collections.max(c, cmp);  Collections.unmodifiableList(l);
list.subList(from, to)                                    // представление, копируй через List.copyOf
String.join(", ", parts);  s.split(",", -1);
```
