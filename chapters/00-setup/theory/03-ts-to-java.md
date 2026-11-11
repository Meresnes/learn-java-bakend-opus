# Урок 3. Переводим TypeScript на Java

В этом уроке 6 шагов. В каждом дана функция на TypeScript, которую ты легко написал бы сам. Твоя задача — написать метод на Java, который ведёт себя так же. Так быстрее всего привыкнуть к новому языку.

## Как проходить урок

- Код пишется в файле [`TsToJava.java`](../exercises/src/main/java/course/ch00/TsToJava.java). Место каждого шага отмечено комментарием `// ШАГ N`.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`TsToJavaTest.java`](../exercises/src/test/java/course/ch00/TsToJavaTest.java).
- Задание говорит, **что** должно получиться. **Как** этого добиться, решаешь ты: нужные инструменты есть в теории шага и в уроке 2. Если совсем застрял, загляни в эталон: [`solutions/.../TsToJava.java`](../solutions/src/main/java/course/ch00/TsToJava.java).

---

## Шаг 1. switch-выражение

### Теория

В TS для «значение по ключу» пишут `switch` с `return` или объект-словарь. В Java (с 14-й версии) есть **switch-выражение**: оно само возвращает значение, не требует `break` и не «проваливается» в следующую ветку.

```java
String size = switch (code) {
    case 1 -> "small";
    case 2, 3 -> "medium";          // несколько значений через запятую
    default -> "large";             // все остальные случаи
};
```

Результат можно сразу вернуть: `return switch (code) { ... };`

В любой ветке справа от стрелки может стоять обычное выражение, в том числе тернарный оператор `условие ? a : b`, он работает как в JS.

### Задание

Найди в `TsToJava.java` блок `// ШАГ 1` с методом `httpStatusText`. Строку с `throw` можно удалить.

Метод получает числовой код HTTP-ответа и должен вернуть его текстовое название. Он должен вести себя так же, как эта функция:

```ts
const httpStatusText = (code: number): string => {
  switch (code) {
    case 200: return "OK";
    case 201: return "Created";
    case 204: return "No Content";
    case 400: return "Bad Request";
    case 401: return "Unauthorized";
    case 403: return "Forbidden";
    case 404: return "Not Found";
    default:  return code >= 500 && code <= 599 ? "Server Error" : "Unknown";
  }
};
```

Что должно получиться:

| Вызов | Результат |
|---|---|
| `httpStatusText(200)` | `"OK"` |
| `httpStatusText(404)` | `"Not Found"` |
| `httpStatusText(503)` | `"Server Error"` |
| `httpStatusText(302)` | `"Unknown"` |

### Проверка

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest.step01*"
```

---

## Шаг 2. Форматирование чисел и деньги

### Теория

Аналог шаблонных строк с форматированием — `String.format`:

```java
String.format("%s is %d years old", name, age);     // %s — строка, %d — целое
String.format(Locale.ROOT, "%.2f", 3.14159);        // "3.14" — два знака после запятой
```

`Locale.ROOT` здесь важен. Без него формат зависит от настроек системы: на русской Windows `%.2f` даст `3,14` с **запятой**. Серверный код не должен зависеть от языка операционной системы.

Вторая ловушка — дробные числа. Как и в JS, `0.1 + 0.2` в Java не равно `0.3`. Поэтому деньги в бэкенде хранят либо целым числом копеек (`long`), либо в `BigDecimal` — типе для точной десятичной арифметики:

```java
BigDecimal.valueOf(1999, 2)                  // 19.99: число 1999 со сдвигом запятой на 2 знака
BigDecimal.valueOf(1999, 2).toPlainString()  // "19.99"
```

Тип `long` — это целое число, как `int`, только с большим диапазоном.

### Задание

Найди блок `// ШАГ 2` с методом `formatPrice`. Строку с `throw` можно удалить.

Метод получает цену в копейках и должен вернуть её строкой в рублях: всегда два знака после **точки**, затем пробел и `RUB`. Отрицательные суммы (например, возврат) тоже должны форматироваться правильно. Аналог на TS:

```ts
const formatPrice = (cents: number) => `${(cents / 100).toFixed(2)} RUB`;
```

Что должно получиться:

| Вызов | Результат |
|---|---|
| `formatPrice(1234)` | `"12.34 RUB"` |
| `formatPrice(5)` | `"0.05 RUB"` |
| `formatPrice(-500)` | `"-5.00 RUB"` |
| `formatPrice(0)` | `"0.00 RUB"` |

### Проверка

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest.step02*"
```

---

## Шаг 3. Разбор строки в список

### Теория

Метод `split` разбивает строку по разделителю и возвращает массив:

```java
String[] parts = "a;b;c".split(";");      // ["a", "b", "c"]
```

Аргумент `split` — **регулярное выражение**, а не обычная строка. Символы `.`, `|`, `+`, `*` в нём особенные, их нужно экранировать двумя обратными слешами: `split("\\.")`.

Ещё пригодится из урока 2: `strip()`, `isEmpty()`, `toLowerCase()`, список `ArrayList` с методами `add` и `contains` (есть ли уже такой элемент).

### Задание

Найди блок `// ШАГ 3` с методом `parseTags`. Строку с `throw` можно удалить.

Пользователь вводит теги одной строкой через запятую, и вводит неаккуратно: с лишними пробелами, пустыми местами между запятыми, в разном регистре, с повторами. Метод должен превратить такую строку в аккуратный список: теги в нижнем регистре, без пробелов по краям, без пустых и без повторов, в порядке первого появления. Если строка не передана или пустая, список пустой. Аналог на TS:

```ts
const parseTags = (input: string | null): string[] => {
  if (!input) return [];
  const result: string[] = [];
  for (const part of input.split(",")) {
    const tag = part.trim().toLowerCase();
    if (tag && !result.includes(tag)) result.push(tag);
  }
  return result;
};
```

Что должно получиться:

| Вызов | Результат |
|---|---|
| `parseTags(" Java, spring ,,JAVA, SQL")` | `["java", "spring", "sql"]` |
| `parseTags(null)` | `[]` |
| `parseTags("")` | `[]` |
| `parseTags(" , ,")` | `[]` |

### Проверка

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest.step03*"
```

---

## Шаг 4. Символы строки

### Теория

К символу строки обращаются методом `charAt`, квадратные скобки для строк не работают:

```java
"java".charAt(0)                       // 'j' — тип char
Character.toUpperCase('j')             // 'J'
```

Разделитель «один или несколько пробельных символов» в `split` записывается регулярным выражением `"\\s+"`:

```java
"a   b  c".split("\\s+")               // ["a", "b", "c"]
```

Осторожно: если строка **начинается** с разделителя, первым элементом будет пустая строка. Строку из одних пробелов лучше обработать отдельно.

Строку по частям собирает `StringBuilder` (урок 2, шаг 6).

### Задание

Найди блок `// ШАГ 4` с методом `initials`. Строку с `throw` можно удалить.

Метод получает полное имя (слова разделены пробелами, возможно несколькими, пробелы могут быть и по краям) и должен вернуть инициалы: первая буква каждого слова в верхнем регистре и точка после неё. Для пустого имени или имени из одних пробелов результат — пустая строка. Аналог на TS:

```ts
const initials = (fullName: string) =>
  fullName.trim().split(/\s+/).filter(Boolean)
    .map(w => w[0].toUpperCase() + ".").join("");
```

Что должно получиться:

| Вызов | Результат |
|---|---|
| `initials("ivan petrovich sidorov")` | `"I.P.S."` |
| `initials("  Anna   Karenina ")` | `"A.K."` |
| `initials("   ")` | `""` |

### Проверка

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest.step04*"
```

---

## Шаг 5. Подстроки и первое исключение

### Теория

Поиск и вырезание частей строки:

```java
String s = "key=value";
int pos = s.indexOf('=');        // 3; если символа нет, вернёт -1
s.substring(0, pos)              // "key"   — с 0 до pos (не включая pos)
s.substring(pos)                 // "=value" — с pos до конца
s.length()                       // 9
```

Когда метод получил данные, с которыми не может работать, он **бросает исключение**. Это аналог `throw new Error(...)` в JS. Для неправильного аргумента в Java принят класс `IllegalArgumentException`:

```java
if (age < 0) {
    throw new IllegalArgumentException("Invalid age: " + age);
}
```

В сообщение полезно включать само неправильное значение: так ошибку проще найти по логам.

### Задание

Найди блок `// ШАГ 5` с методом `maskEmail`. Строку с `throw` можно удалить.

В логах и ответах API e-mail часто маскируют, чтобы не светить персональные данные. Метод получает e-mail и должен скрыть его часть до `@`: остаются первый и последний символы, между ними три звёздочки. Если до `@` всего один символ, после него просто идут три звёздочки. Домен (всё начиная с `@`) не меняется.

Если в строке нет `@` или перед `@` ничего нет, это не e-mail. Тогда метод должен бросить `IllegalArgumentException` с сообщением `Invalid email: <переданная строка>`. Аналог на TS:

```ts
const maskEmail = (email: string) => {
  const at = email.indexOf("@");
  if (at <= 0) throw new Error("Invalid email: " + email);
  const local = email.slice(0, at);
  const domain = email.slice(at);
  const masked = local.length === 1
    ? local + "***"
    : local[0] + "***" + local[local.length - 1];
  return masked + domain;
};
```

Что должно получиться:

| Вызов | Результат |
|---|---|
| `maskEmail("romeo@mail.com")` | `"r***o@mail.com"` |
| `maskEmail("a@b.io")` | `"a***@b.io"` |
| `maskEmail("broken")` | исключение `IllegalArgumentException` |
| `maskEmail("@mail.com")` | исключение `IllegalArgumentException` |

### Проверка

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest.step05*"
```

---

## Шаг 6 ★. Проверка символов

### Теория

В TS такую задачу решают регулярными выражениями. В Java они тоже есть, но для простых проверок удобнее класс `Character`:

```java
Character.isDigit('7')          // true  — цифра
Character.isUpperCase('A')      // true  — заглавная буква
Character.isLowerCase('a')      // true  — строчная буква
Character.isWhitespace(' ')     // true  — пробел, табуляция, перевод строки
```

Перебор символов строки: `for (char c : text.toCharArray())`.

Переменная типа `boolean` хранит `true` или `false`. Её удобно использовать как флажок: «встречалась ли уже цифра».

### Задание

Найди блок `// ШАГ 6` с методом `isStrongPassword`. Строку с `throw` можно удалить.

Метод проверяет пароль при регистрации. Пароль считается надёжным, если выполняются **все** условия:

- длина не меньше 8 символов;
- есть хотя бы одна цифра;
- есть хотя бы одна заглавная буква;
- есть хотя бы одна строчная буква;
- нет пробельных символов.

Если пароль не передан, он ненадёжный. Аналог на TS:

```ts
const isStrong = (p?: string) =>
  !!p && p.length >= 8 && /\d/.test(p) && /[A-Z]/.test(p) && /[a-z]/.test(p) && !/\s/.test(p);
```

Что должно получиться:

| Вызов | Результат | Почему |
|---|---|---|
| `isStrongPassword("Secret123")` | `true` | |
| `isStrongPassword("short1A")` | `false` | меньше 8 символов |
| `isStrongPassword("alllowercase1")` | `false` | нет заглавной буквы |
| `isStrongPassword("NoDigitsHere")` | `false` | нет цифры |
| `isStrongPassword("With Space1")` | `false` | есть пробел |
| `isStrongPassword(null)` | `false` | пароль не передан |

### Проверка

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest.step06*"
```

---

## Урок пройден

Все проверки урока:

```bash
./gradlew :ch00-setup:test --tests "*TsToJavaTest"
```

Должно быть `passed 18 / 18`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch00/TsToJava.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Тема | Правило |
|---|---|
| switch | `switch (x) { case 1 -> ...; default -> ...; }` возвращает значение |
| формат | `String.format(Locale.ROOT, ...)`, иначе запятая вместо точки |
| деньги | `long` копеек или `BigDecimal`, никогда `double` |
| split | аргумент — регулярное выражение: `"\\."`, `"\\s+"` |
| символы | `charAt(i)`, `Character.isDigit(c)`, тип `char` в одинарных кавычках |
| ошибка в аргументе | `throw new IllegalArgumentException("...: " + value)` |

## Почитать глубже (необязательно)

- Dev.java — Switch Expressions: https://dev.java/learn/language-basics/switch-expression/
- Baeldung — Guide to java.util.Formatter: https://www.baeldung.com/java-string-formatter
- Baeldung — BigDecimal and BigInteger: https://www.baeldung.com/java-bigdecimal-biginteger
