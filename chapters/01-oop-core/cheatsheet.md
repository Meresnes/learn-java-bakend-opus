# Шпаргалка · Глава 01

## Класс с инкапсуляцией

```java
public class Account {
    private static final AtomicLong SEQ = new AtomicLong();   // общее для всех
    private final String id;                                   // неизменяемое
    private long balance;                                      // состояние

    public Account(String owner) {
        if (owner == null || owner.isBlank()) throw new IllegalArgumentException("owner");
        this.id = "ACC-" + SEQ.incrementAndGet();
    }
    public List<Long> history() { return List.copyOf(history); }   // не отдаём внутренности
    public static Account of(String owner) { return new Account(owner); }   // фабрика
}
```

## Наследование и интерфейсы

```java
public abstract class Item {
    public abstract int loanDays();                          // обязан реализовать наследник
    public LocalDate due(LocalDate d) { return d.plusDays(loanDays()); }   // template method
}
public class Book extends Item { @Override public int loanDays() { return 21; } }

public interface FeePolicy {
    long fee(long days);                                     // абстрактный
    default long total(List<Long> ds) { ... }                // default
    static FeePolicy none() { return d -> 0; }               // static + лямбда
}
public class Capped implements FeePolicy {                   // композиция (decorator)
    private final FeePolicy inner; ...
}
```

## equals / hashCode / toString

```java
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Member m)) return false;
    return id == m.id;
}
@Override public int hashCode() { return Objects.hash(id); }
@Override public String toString() { return "Member{id=" + id + "}"; }   // без PII
```

## record

```java
public record Money(long cents, String currency) {
    public Money {                                  // компактный конструктор
        Objects.requireNonNull(currency);
        currency = currency.toUpperCase();          // нормализация
    }
    public Money plus(Money o) { return new Money(cents + o.cents, currency); }
}
record Order(String id, List<String> items) { Order { items = List.copyOf(items); } }
```

## enum

```java
enum Level {
    BASIC(3), PREMIUM(10);
    private final int max;
    Level(int max) { this.max = max; }
    int max() { return max; }
}
Level.valueOf("BASIC");  Level.values();  level.name();   // ordinal() в БД не храним
```

## sealed + switch

```java
sealed interface Event permits A, B {}
record A(String id) implements Event {}
record B(String id, int n) implements Event {}

String s = switch (event) {
    case A a -> "A " + a.id();
    case B(String id, int n) when n > 0 -> "B+ " + id;
    case B(var id, var n) -> "B " + id;
};   // без default — компилятор проверяет полноту
```

## Исключения

```java
class NotFound extends RuntimeException {             // unchecked (бизнес)
    NotFound(String id) { super("Not found: " + id); }
}
class BadConfig extends Exception { ... }             // checked → throws обязателен

try { Integer.parseInt(s); }
catch (NumberFormatException e) { throw new BadConfig("bad: " + s, e); }   // с cause!

try (var conn = ds.getConnection(); var ps = conn.prepareStatement(sql)) { ... }   // авто-close
catch (A | B e) { ... }                                                            // multi-catch
```

| Исключение | Когда |
|---|---|
| `IllegalArgumentException` | плохой аргумент |
| `IllegalStateException` | объект в неподходящем состоянии |
| `NullPointerException` (`requireNonNull`) | null там, где нельзя |
| `UnsupportedOperationException` | операция не поддерживается |
| своё `XxxNotFoundException` | бизнес-ошибка → HTTP 404 (глава 07) |
