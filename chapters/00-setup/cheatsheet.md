# Шпаргалка · Глава 00

## Gradle

```bash
./gradlew :ch00-setup:test                 # мои решения
./gradlew :ch00-setup:test -Psolutions     # эталон
./gradlew :ch00-setup:test --tests "*Warmup*"
./gradlew clean build
```

## Типы

```java
int i = 42;  long l = 42L;  double d = 4.2;  boolean b = true;  char c = 'x';
String s = "text";
var list = new ArrayList<String>();          // тип выводится, но статический
final int max = 10;                          // const
BigDecimal money = new BigDecimal("12.34");  // деньги
```

## Сравнение

```java
a == b                  // примитивы
a.equals(b)             // объекты (строки!)
Objects.equals(a, b)    // объекты, null-безопасно
"lit".equals(input)     // литерал слева — нет NPE
s.equalsIgnoreCase(t)
```

## Строки

```java
s.isBlank()  s.strip()  s.toLowerCase()  s.split(",")  s.contains("x")
s.substring(0, 3)  s.indexOf('@')  s.charAt(0)  s.repeat(3)
String.join(", ", list)
"%s = %d".formatted(name, n)
String.format(Locale.ROOT, "%.2f", x)
new StringBuilder().append(a).append(b).reverse().toString()
```

## Коллекции

```java
List<String> l = new ArrayList<>();   l.add("a");  l.get(0);  l.size();  l.contains("a");
List<String> ro = List.of("a", "b");  // неизменяемый
Map<String, Integer> m = new HashMap<>();
m.put("k", 1);  m.get("k");  m.getOrDefault("x", 0);  m.merge("k", 1, Integer::sum);
for (var e : m.entrySet()) { e.getKey(); e.getValue(); }
```

## Управление

```java
for (int i = 0; i < n; i++) {}
for (String x : list) {}
String r = switch (code) { case 1, 2 -> "low"; default -> "high"; };
throw new IllegalArgumentException("bad input: " + x);
```

## Ловушки

| Ловушка | Правильно |
|---|---|
| `s == "yes"` | `"yes".equals(s)` |
| `5 / 2 == 2` | `5 / 2.0`, `(double) a / b` |
| `Integer x = null; int y = x;` → NPE | проверяй null |
| `List.of(..).add(..)` → исключение | `new ArrayList<>(List.of(..))` |
| `"%.2f"` даёт `12,35` | `String.format(Locale.ROOT, ...)` |
| `split(".")` | `split("\\.")` |
