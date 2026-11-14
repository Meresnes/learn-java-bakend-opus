# Глава 12. Docker и эксплуатация

**Время:** ~6–8 часов · **Модуль Gradle:** `:ch12-docker-ops`

## Цели главы

- Разделять настройки по окружениям: профили `dev` и `prod`, секреты и адреса — из переменных окружения.
- Собирать настройки в типизированный record с проверкой при старте.
- Писать полезные логи: SLF4J, уровни, номер запроса через MDC.
- Показывать здоровье приложения через Actuator, писать свои проверки.
- Собирать образ Spring Boot: многоступенчатый Dockerfile, слои, не root.
- Запускать приложение с базой одной командой: docker compose, healthcheck, тома.

Нужен запущенный **Docker Desktop**: тесты поднимают PostgreSQL через Testcontainers, а в уроке 3 собирают и запускают твой образ.

## Уроки

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

| # | Урок (теория и задания по шагам) | Где работаешь | Тесты |
|---|---|---|---|
| 1 | [Конфигурация и логи](theory/01-config-logging.md) | `application*.yml`, `config`, `logging` | `ConfigTest` |
| 2 | [Actuator: здоровье приложения](theory/02-actuator.md) | `application.yml`, `health` | `ActuatorTest` |
| 3 | [Docker: образ и docker compose](theory/03-docker.md) | `exercises/Dockerfile`, `exercises/compose.yaml` | `DockerTest` |

Код — в [`exercises/src/main/`](exercises/src/main/), готовые классы — в [`shared/`](shared/src/main/).

```bash
./gradlew :ch12-docker-ops:test
./gradlew :ch12-docker-ops:test --tests "*DockerTest"
./gradlew :ch12-docker-ops:test -Psolutions
```

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Почему пароль базы для prod не пишут в `application-prod.yml`?
   <details><summary>Ответ</summary>Файл лежит в репозитории, и пароль увидит каждый, у кого есть доступ к коду, а сменить его можно только новой сборкой. Секреты передают окружением: переменными, секретами оркестратора.</details>
2. Чем `spring.profiles.default` отличается от `spring.profiles.active`?
   <details><summary>Ответ</summary><code>default</code> включается, только если профиль не выбран явно. <code>active</code> в файле перебил бы выбор из окружения, и контейнер с <code>SPRING_PROFILES_ACTIVE=prod</code> работал бы не так, как задумано.</details>
3. Зачем убирать значение из MDC в `finally`?
   <details><summary>Ответ</summary>Сервер обрабатывает запросы пулом потоков. Значение, оставленное в MDC, достанется следующему запросу в этом потоке, и в логах появятся чужие номера.</details>
4. Чем liveness отличается от readiness?
   <details><summary>Ответ</summary>Liveness — жив ли процесс: если нет, его перезапускают. Readiness — готов ли он принимать запросы: если нет, на него временно не направляют трафик, но не перезапускают.</details>
5. Зачем раскладывать jar Spring Boot на слои?
   <details><summary>Ответ</summary>Docker кеширует неизменившиеся слои. Библиотеки меняются редко, код — часто. Отдельные слои позволяют при правке кода пересобирать и передавать только маленький слой с приложением.</details>
6. Почему приложение в контейнере обращается к базе по адресу `db:5432`, а не `localhost:5432`?
   <details><summary>Ответ</summary>У каждого контейнера свой <code>localhost</code>. Compose создаёт общую сеть, в которой сервисы доступны по именам.</details>
7. Что делает `depends_on` без `condition: service_healthy`?
   <details><summary>Ответ</summary>Ждёт только запуска контейнера базы, а не её готовности. Приложение может стартовать раньше, чем PostgreSQL начнёт принимать соединения, и упасть.</details>
