# Глава 00. Окружение и «Java глазами JS-разработчика»

**Время:** ~5–6 часов · **Модуль Gradle:** `:ch00-setup`

## Цели главы

- Установить JDK 21 и IntelliJ IDEA, открыть курс как Gradle-проект.
- Понять, как Gradle соотносится с npm, и уметь запускать тесты задач.
- Перенести привычные понятия из JS/TS на Java: типы, строки, сравнение, null, коллекции, пакеты.
- Поднять PostgreSQL в Docker (понадобится с главы 05, но лучше проверить сразу).

## Уроки

| # | Урок | Файл с кодом |
|---|---|---|
| 1 | [JDK, IntelliJ, Gradle](theory/01-jdk-ide-gradle.md) | запустить `./gradlew :ch00-setup:test` |
| 2 | [Java для JS/TS-разработчика](theory/02-java-for-js-devs.md) | [`Warmup.java`](exercises/src/main/java/course/ch00/Warmup.java) |
| 3 | [Перевод с TS на Java: switch, форматирование, строки](theory/03-ts-to-java.md) | [`TsToJava.java`](exercises/src/main/java/course/ch00/TsToJava.java) |
| 4 | [Docker и PostgreSQL](theory/04-docker-postgres.md) | `docker compose up -d` + подключение из IntelliJ |

После уроков: [шпаргалка](cheatsheet.md) и вопросы для самопроверки ниже.

## Как проходить уроки

Каждый урок — один файл из таблицы выше. Внутри он разбит на шаги: **теория → задание → проверка**. Открой рядом файл урока и файл с кодом, делай шаги по порядку и после каждого запускай его проверку (команда указана в конце шага).

Задание описывает, **что** должно получиться. **Как** этого добиться, решаешь ты: нужные инструменты есть в теории шага. Если застрял надолго, посмотри эталон в [`solutions/`](solutions/src/main/java/course/ch00/).

## Вопросы для самопроверки

1. Чем отличается `==` от `.equals()` для строк?
   <details><summary>Ответ</summary><code>==</code> сравнивает ссылки (тот же ли это объект в памяти), <code>equals</code> сравнивает содержимое. Для строк и любых объектов почти всегда нужен <code>equals</code>. Для примитивов (<code>int</code>, <code>boolean</code>) используется <code>==</code>.</details>
2. Почему `5 / 2` в Java даёт `2`, а в JS `2.5`?
   <details><summary>Ответ</summary>В Java деление двух <code>int</code> целочисленное. Чтобы получить дробь, один из операндов должен быть <code>double</code>: <code>5 / 2.0</code> или <code>(double) a / b</code>.</details>
3. Что такое `int` и `Integer`, и почему `List<int>` не компилируется?
   <details><summary>Ответ</summary><code>int</code> — примитив, <code>Integer</code> — объект-обёртка (может быть <code>null</code>). Generics работают только с объектами, поэтому <code>List&lt;Integer&gt;</code>. Java сама конвертирует их туда-обратно (autoboxing), но <code>null</code> в <code>Integer</code> при распаковке даст <code>NullPointerException</code>.</details>
4. Какой аналог `package.json` и `node_modules` в Gradle?
   <details><summary>Ответ</summary><code>build.gradle.kts</code> описывает зависимости и задачи (как <code>package.json</code>). Скачанные библиотеки лежат в общем кэше <code>~/.gradle/caches</code>, а не в папке проекта. <code>gradlew</code> — закреплённая версия самого Gradle (как <code>packageManager</code> + corepack).</details>
5. Чем `String` отличается от `StringBuilder`?
   <details><summary>Ответ</summary><code>String</code> неизменяем: каждая конкатенация создаёт новую строку. <code>StringBuilder</code> изменяемый буфер, его используют для сборки строки в цикле.</details>
