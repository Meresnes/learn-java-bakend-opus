# Итоговый проект. Library Hub

**Время:** 3–4 недели по ~10 часов · **Модуль Gradle:** `:p04-library-hub` · **Нужны главы:** все

Сервис библиотеки целиком: PostgreSQL и Flyway, Spring Boot со слоистой архитектурой, JWT и роли, поиск с фильтрами и пагинацией, выдачи с правилами, обмен каталогом в XML, отчёты на Stream API, React-фронтенд и запуск одной командой в Docker.

В отличие от мини-проектов, здесь почти ничего не дано. Есть контракт, тесты и пустые пакеты. Как разложить код, какие классы завести, какие запросы писать — решаешь ты, опираясь на главы курса.

## Документы

| Документ | Что в нём |
|---|---|
| [SPEC.md](SPEC.md) | требования: роли, схема данных (ER-диаграмма), API, форматы, фронтенд, запуск, критерии приёмки |
| [MILESTONES.md](MILESTONES.md) | 8 этапов: цель, где писать, подсказки, ссылки на главы, команда проверки |

## Файлы

| Что | Где |
|---|---|
| главный класс (готов) | [`shared/src/main/java/hub/LibraryHubApplication.java`](shared/src/main/java/hub/LibraryHubApplication.java) |
| твой бэкенд | [`exercises/src/main/java/hub/`](exercises/src/main/java/hub/): пустые пакеты по функциям |
| настройки (готовы) | [`exercises/src/main/resources/application.yml`](exercises/src/main/resources/application.yml) |
| миграции | [`exercises/src/main/resources/db/migration/`](exercises/src/main/resources/db/migration/) |
| твой фронтенд | [`exercises/frontend/`](exercises/frontend/): заготовка Vite + React + React Router |
| образы и запуск | `exercises/Dockerfile`, `exercises/compose.yaml` (заготовки) |
| приёмочные тесты (не менять) | [`exercises/src/test/java/hub/`](exercises/src/test/java/hub/): `Stage1…Stage8` |
| эталон | [`solutions/`](solutions/): бэкенд, фронтенд, Dockerfile, compose |

## Как работать

1. Прочитай SPEC.md целиком. Нарисуй для себя, какие классы будут у каждой функции.
2. Иди по этапам MILESTONES.md. Этап готов, когда его тесты зелёные:

   ```bash
   ./gradlew :p04-library-hub:test --tests "*Stage3*"
   ```

3. Все тесты: `./gradlew :p04-library-hub:test` → должно быть `passed 29 / 29`. Эталон: `-Psolutions`.
4. Запускай приложение и смотри API в Swagger UI: `./gradlew :p04-library-hub:bootRun` (нужна база курса: `docker compose up -d` в корне), http://localhost:8080/swagger-ui.html.

Тесты поднимают PostgreSQL через Testcontainers, нужен запущенный Docker Desktop. Перед каждым тестом схема пересоздаётся по твоим миграциям, а время в приложении — 1 марта 2026 года.

## Эталон

Эталон проходит все тесты и запускается одной командой (из папки `projects/04-library-hub`):

```bash
./gradlew :p04-library-hub:bootJar -Psolutions
```

```bash
cp solutions/.env.example solutions/.env
```

```bash
docker compose -f solutions/compose.yaml --env-file solutions/.env up --build -d
```

Открой http://localhost:8080 и войди как `admin` с паролем из `solutions/.env`. Остановить: `docker compose -f solutions/compose.yaml down` (с `-v` — вместе с данными).

Смотри в эталон, когда этап сделан, — сравнить решения. Или когда застрял надолго.

Отметь проект в [`PROGRESS.md`](../../PROGRESS.md).
