# Java Backend для React-разработчика

Практический курс: от уверенной Java к fullstack на **Spring Boot + PostgreSQL + React**.
Формат как во freeCodeCamp: короткая теория → задачи с автопроверкой тестами → мини-проекты → итоговый проект.

**Стек:** Java 21 · Gradle (Kotlin DSL) · Spring Boot 3 · Spring Data JPA / Hibernate · PostgreSQL · Flyway · Jackson (JSON + XML) · JUnit 5 / AssertJ / Mockito / Testcontainers · Spring Security + JWT · Docker · React + TypeScript

**Темп основной части** — ~10 часов в неделю, 10–12 недель. После Library Hub можно переходить ко второй части в своём темпе. Прогресс отмечай в [PROGRESS.md](PROGRESS.md).

## Быстрый старт

1. Установи JDK 21 и IntelliJ IDEA → [Глава 00, урок 1](chapters/00-setup/theory/01-jdk-ide-gradle.md).
2. Открой папку в IntelliJ как Gradle-проект.
3. Проверь, что всё работает:
   ```bash
   ./gradlew :ch00-setup:test -Psolutions
   ```
   В конце должно быть `==== [SOLUTIONS] ch00-setup: passed 29 / 29  -- all green! ====`.

## Как устроена глава

```
chapters/NN-name/
├── README.md        цели, порядок уроков, вопросы для самопроверки
├── theory/*.md      уроки: теория и задания по шагам (проходить по порядку)
├── cheatsheet.md    шпаргалка на одну страницу
├── exercises/
│   ├── src/main/java   ← ТВОЙ код: задачи с TODO и баги «ИСПРАВИТЬ»
│   └── src/test/java   тесты-проверки (не меняй их)
└── solutions/
    └── src/main/java   эталонные решения (смотреть после своей попытки)
```

Урок — это один файл `theory/NN-*.md`, разбитый на шаги. Каждый шаг: **теория → задание → проверка**.

1. Открой рядом файл урока и файл с кодом (он указан в начале урока).
2. Прочитай теорию шага и задание. Задание описывает, **что** должно получиться. **Как** это сделать, решаешь ты: инструменты есть в теории шага.
3. Напиши код в месте, отмеченном комментарием `// ШАГ N`.
4. Запусти проверку шага. Команда стоит в конце шага, например:
   ```bash
   ./gradlew :ch00-setup:test --tests "*WarmupTest.step01*"
   ```
   В IntelliJ то же самое делает зелёная стрелка слева от теста.
5. Тест зелёный — переходи к следующему шагу. Красный — прочитай сообщение под тестом.
6. После урока сравни свой код с `solutions/` и отметь урок в `PROGRESS.md`.

| Команда | Что делает |
|---|---|
| `./gradlew :chNN-name:test` | проверить свои решения главы |
| `./gradlew :chNN-name:test --tests "*ClassName*"` | только один тестовый класс |
| `./gradlew :chNN-name:test -Psolutions` | прогнать те же тесты на эталоне |
| `./gradlew :pNN-name:test --tests "*Stage1*"` | один этап мини-проекта |
| `./gradlew test` | все главы |

Виды шагов:
- **Написать.** В коде стоит заглушка `throw new UnsupportedOperationException("ШАГ N ещё не сделан")`. Её можно удалить и написать свой код.
- **Исправить баг.** Код уже написан, но работает неправильно. В задании описано, как должно быть.
- **★** Шаг со звёздочкой, посложнее.

## Карта курса

| # | Глава | Неделя |
|---|---|---|
| 00 | [Окружение и Java глазами JS-разработчика](chapters/00-setup/README.md) | 1 |
| 01 | [ООП, records, enums, sealed, исключения](chapters/01-oop-core/README.md) | 1–2 |
| 02 | [Generics, коллекции, Optional, утилиты](chapters/02-collections-generics/README.md) | 2 |
| 03 | [Лямбды и Stream API](chapters/03-streams/README.md) | 3 |
| 🔨 | [Мини-проект 1: Library Analyzer](projects/01-library-analyzer/README.md) | 4 |
| 04 | [Jackson: JSON и XML](chapters/04-jackson-json-xml/README.md) | 4–5 |
| 05 | [SQL, PostgreSQL, JDBC, паттерн DAO](chapters/05-sql-jdbc/README.md) | 5 |
| 🔨 | [Мини-проект 2: Catalog Exchange](projects/02-catalog-exchange/README.md) | 6 |
| 06 | [Spring Core: IoC, DI, бины](chapters/06-spring-core/README.md) | 6–7 |
| 07 | [Spring Boot и REST API](chapters/07-spring-boot-rest/README.md) | 7 |
| 08 | [Spring Data JPA, Hibernate, Flyway](chapters/08-spring-data-jpa/README.md) | 8 |
| 09 | [Архитектура и паттерны](chapters/09-architecture/README.md) | 9 |
| 🔨 | [Мини-проект 3: Catalog API](projects/03-catalog-api/README.md) | 9–10 |
| 10 | [Тестирование: JUnit, Mockito, срезы, Testcontainers](chapters/10-testing/README.md) | 10 |
| 11 | [Spring Security и JWT](chapters/11-security-jwt/README.md) | 11 |
| 12 | [Docker и эксплуатация](chapters/12-docker-ops/README.md) | 11 |
| 13 | [Интеграция с React](chapters/13-react-integration/README.md) | 12 |
| 🏁 | [Итоговый проект «Library Hub»](projects/04-library-hub/README.md) | 12+ |

## Часть 2. Работа с Java-бэкендом Unidata

Продолжай на JDK 21. Новые модули проверяют совместимость с Java 11 через `--release 11`. В главах 15 и 16 используется Spring Framework 5.3.39 без Boot. Для главы 16 запусти Docker Desktop. Testcontainers создаст временную базу PostgreSQL 16.

| № | Глава | Время |
|---|---|---|
| 14 | [Advanced Java — Reflection, аннотации и файлы](chapters/14-advanced-java/README.md) | 5–7 ч |
| 15 | [Spring Framework — контексты, AOP и события](chapters/15-advanced-spring/README.md) | 5–7 ч |
| 16 | [Spring JDBC и продвинутый PostgreSQL](chapters/16-spring-jdbc-postgres/README.md) | 8–10 ч |
| 17 | [JAX-RS, Apache CXF и Tomcat](chapters/17-jaxrs-cxf/README.md) | 3–5 ч |
| 18 | [JAXB, XJC и XSD](chapters/18-jaxb-xsd/README.md) | 3–5 ч |
| 19 | [Архитектура модулей и Pipeline](chapters/19-enterprise-architecture/README.md) | 4–6 ч |
| 20 | [OpenSearch и PostgreSQL](chapters/20-opensearch/README.md) | 3–5 ч |
| 21 | [Spring Batch и перезапуск](chapters/21-spring-batch/README.md) | 3–5 ч |
| 22 | [Hazelcast, JMS и события](chapters/22-hazelcast-jms/README.md) | 3–5 ч |
| 23 | [Практикум по отладке Unidata](chapters/23-unidata-debugging/README.md) | 3–5 ч |
| 🏁 | [Итоговый проект «Mini MDM Platform»](projects/05-mini-mdm/README.md) | 6 этапов |

В главах 20, 21 и в Mini MDM Platform для тестов нужен Docker Desktop. В главе 17 тесты сами поднимают встроенный Tomcat. В главе 23 Docker нужен для практики удалённой отладки. Проверки глав 17–23 и проекта работают без корпоративного Nexus и запущенной Unidata.

Полное техзадание курса — в [COURSE_PROMPT.md](COURSE_PROMPT.md).

## Что нужно установить

| Что | С какой главы | Зачем |
|---|---|---|
| JDK 21, IntelliJ IDEA | 00 | весь курс |
| Docker Desktop | 05 | PostgreSQL; с главы 10 тесты сами поднимают контейнеры (Testcontainers), в главе 12 собираются образы |
| Node.js 20+ | 13 | фронтенд на React и тесты Vitest |

## База данных

С главы 05 нужен PostgreSQL в Docker:
```bash
docker compose up -d
```
Подключение: `jdbc:postgresql://localhost:5432/course`, логин и пароль `course` / `course`. Каждая глава и проект держат таблицы в своей схеме (`ch05`, `p02`, `ch08`, `p03`, `hub`...).

Главы 10, 12 и итоговый проект этой базой в тестах не пользуются: Testcontainers поднимает для тестов отдельный PostgreSQL.

## Особые главы

- **Глава 10** проверяет не твой код, а твои тесты: они должны проходить на правильном коде и падать на «мутантах» — копиях классов с намеренными ошибками.
- **Глава 13** состоит из двух частей: бэкенд проверяется Gradle, фронтенд — `npm test` в папке `chapters/13-react-integration/frontend`.
- **Итоговый проект** дан не заготовками, а контрактом: [SPEC.md](projects/04-library-hub/SPEC.md), [этапы](projects/04-library-hub/MILESTONES.md) и приёмочные тесты.

## Совет

Сделай `git init` и коммить после каждой решённой главы. Будет видно прогресс, и можно откатить неудачный эксперимент.
