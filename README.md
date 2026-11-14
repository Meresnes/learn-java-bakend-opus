# Java Backend для React-разработчика

Практический курс: от уверенной Java к fullstack на **Spring Boot + PostgreSQL + React**.
Формат как во freeCodeCamp: короткая теория → задачи с автопроверкой тестами → мини-проекты → итоговый проект.

**Стек:** Java 21 · Gradle (Kotlin DSL) · Spring Boot 3 · Spring Data JPA / Hibernate · PostgreSQL · Flyway · Jackson (JSON + XML) · JUnit 5 / AssertJ / Mockito / Testcontainers · Spring Security + JWT · Docker · React + TypeScript

**Темп:** ~10 часов в неделю, 10–12 недель. Прогресс отмечай в [PROGRESS.md](PROGRESS.md).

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
| 04 | Jackson: JSON и XML | 4–5 |
| 05 | SQL, PostgreSQL, JDBC, паттерн DAO | 5 |
| 🔨 | Мини-проект 2: CRUD DAO + XML-обмен | 6 |
| 06 | Spring Core: IoC, DI, бины | 6–7 |
| 07 | Spring Boot и REST API | 7 |
| 08 | Spring Data JPA, Hibernate, Flyway | 8 |
| 09 | Архитектура и паттерны | 9 |
| 🔨 | Мини-проект 3: REST API «Каталог» | 9–10 |
| 10 | Тестирование | 10 |
| 11 | Spring Security + JWT | 11 |
| 12 | Docker и эксплуатация | 11 |
| 13 | Интеграция с React | 12 |
| 🏁 | Итоговый проект «Library Hub» | 12+ |

Главы появляются по мере генерации курса. Полное техзадание курса — в [COURSE_PROMPT.md](COURSE_PROMPT.md).

## База данных

С главы 05 нужен PostgreSQL в Docker:
```bash
docker compose up -d
```
Подключение: `jdbc:postgresql://localhost:5432/course`, логин и пароль `course` / `course`.

## Совет

Сделай `git init` и коммить после каждой решённой главы. Будет видно прогресс, и можно откатить неудачный эксперимент.
