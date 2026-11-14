# Урок 3. Docker: образ и docker compose

Приложение готово к серверу: настройки приходят из окружения, здоровье видно снаружи. Осталось упаковать его так, чтобы оно одинаково запускалось где угодно. В уроке 2 шага: Dockerfile для Spring Boot и `compose.yaml` с приложением и базой.

## Как проходить урок

- Файлы: [`exercises/Dockerfile`](../exercises/Dockerfile) и [`exercises/compose.yaml`](../exercises/compose.yaml).
- Нужен запущенный Docker Desktop. Тест шага 1 по-настоящему собирает образ и запускает контейнер, первый раз скачивается базовый образ (около 100 МБ).
- Готовый jar собирает Gradle: `./gradlew :ch12-docker-ops:bootJar` кладёт его в `build/libs/app.jar`. Перед тестами это происходит само.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`DockerTest.java`](../exercises/src/test/java/course/ch12/DockerTest.java).
- Эталон: [`solutions/Dockerfile`](../solutions/Dockerfile), [`solutions/compose.yaml`](../solutions/compose.yaml).

## Образ и контейнер

- **Образ** — неизменяемый шаблон: файловая система с JRE и приложением плюс команда запуска. Собирается по **Dockerfile**.
- **Контейнер** — запущенный экземпляр образа со своими переменными окружения и портами. Из одного образа запускают сколько угодно контейнеров: `dev`, `prod`, тесты.

Образ собирается **один раз**, а отличия между окружениями передаются при запуске переменными. Поэтому в уроке 1 всё, что отличается, вынесено в окружение.

Аналогия из фронтенда: `npm run build` собирает статику один раз, а адрес API приходит из окружения.

---

## Шаг 1. Dockerfile

### Теория

Dockerfile — инструкции сборки образа сверху вниз:

```dockerfile
FROM eclipse-temurin:21-jre-alpine          # базовый образ: Linux + Java 21 (только среда выполнения)
WORKDIR /app                                # рабочая папка внутри образа
COPY build/libs/app.jar app.jar             # файл из контекста сборки → в образ
EXPOSE 8080                                 # документирует порт приложения
ENTRYPOINT ["java", "-jar", "app.jar"]      # команда запуска контейнера
```

```bash
docker build -f exercises/Dockerfile -t library-status .      # . — контекст: папка, из которой берутся файлы для COPY
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod -e DB_URL=... library-status
```

Такой образ работает, но в реальных проектах его улучшают:

**JRE, а не JDK.** Для запуска компилятор не нужен. Образ `eclipse-temurin:21-jre-alpine` в разы меньше JDK: быстрее скачивается, меньше уязвимостей.

**Слои.** Каждая инструкция образа — слой, и Docker переиспользует неизменившиеся слои из кеша. Fat jar Spring Boot — один большой файл: правка одной строки кода меняет весь jar, а с ним и слой на 30+ МБ, хотя библиотеки не менялись. Spring Boot умеет разложить jar на слои — библиотеки отдельно, код отдельно:

```bash
java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted
# extracted/dependencies/           библиотеки (меняются редко)
# extracted/spring-boot-loader/     загрузчик Spring Boot
# extracted/snapshot-dependencies/  SNAPSHOT-библиотеки
# extracted/application/            твой код и ресурсы (меняются часто)
```

Слои копируют в образ отдельными `COPY` — от редко меняющихся к часто меняющимся. Запускают тогда не `-jar`, а загрузчик Spring Boot: `java org.springframework.boot.loader.launch.JarLauncher`.

**Многоступенчатая сборка.** Раскладка на слои — промежуточная работа, её результат нужен, а сам исходный jar в итоговом образе лишний. В одном Dockerfile может быть несколько стадий `FROM`, и итоговый образ — последняя стадия. Из предыдущих в неё копируют только нужное:

```dockerfile
FROM eclipse-temurin:21-jre-alpine AS prepare
WORKDIR /build
COPY something .
RUN ...                                     # команда при сборке образа

FROM eclipse-temurin:21-jre-alpine
COPY --from=prepare /build/result/ ./       # из предыдущей стадии
```

Часто первой стадией собирают и сам проект (`FROM gradle:...` + `RUN gradle bootJar`): тогда на машине не нужна даже Java. В курсе jar собирает Gradle снаружи, так сборка образа быстрее.

**Не root.** По умолчанию процесс в контейнере работает от `root`. Если приложение взломают, у атакующего будут лишние права. Создай в образе обычного пользователя и переключись на него:

```dockerfile
RUN addgroup -S app && adduser -S app -G app      # команды Alpine Linux
USER app                                          # дальше и при запуске — от него
```

Папки, куда приложение пишет, должны принадлежать этому пользователю (`chown`).

**Память.** Java в контейнере видит лимит памяти контейнера. `-XX:MaxRAMPercentage=75` отдаёт под heap 75% лимита.

### Задание

Напиши [`exercises/Dockerfile`](../exercises/Dockerfile) для образа приложения главы:

- в итоговом образе только JRE 21 и приложение, разложенное на слои Spring Boot; раскладка — в отдельной стадии сборки;
- приложение работает не от root; папка выгрузок по умолчанию (`/app/exports`, урок 1) существует, и приложение может в неё писать;
- порт приложения 8080 объявлен;
- без переменной `SPRING_PROFILES_ACTIVE` контейнер стартует с профилем `prod`.

Что должно получиться:

| Проверка | Результат |
|---|---|
| инструкции `FROM` | не меньше двух, последняя — с JRE |
| `EXPOSE` | 8080 |
| `docker build` | собирается без ошибок |
| пользователь образа | не root |
| `docker run` с `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` | профиль `prod`, `/actuator/health` — 200, `UP` |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*DockerTest.step01*"
```

---

## Шаг 2. docker compose: приложение и база

### Теория

Приложению нужна база, фронтенду — приложение. Запускать каждый контейнер командой с десятком параметров неудобно. **docker compose** описывает несколько контейнеров одним файлом и запускает их одной командой. В корне курса уже лежит такой файл для учебной базы.

```yaml
services:
  cache:
    image: redis:7-alpine                          # готовый образ
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]           # как понять, что сервис готов
      interval: 5s
      retries: 10

  api:
    build:
      context: ..                                  # контекст сборки, относительно этого файла
      dockerfile: api/Dockerfile
    ports:
      - "8081:8080"                                # порт машины : порт контейнера
    environment:
      REDIS_HOST: cache                            # другие сервисы доступны по имени сервиса
      API_KEY: ${API_KEY:?API_KEY is required}     # из окружения или файла .env; нет — ошибка
    depends_on:
      cache:
        condition: service_healthy                 # стартовать, когда cache прошёл healthcheck

volumes:
  cache-data:                                      # именованный том: данные переживают пересоздание контейнера
```

- Сервисы видят друг друга **по имени сервиса**: изнутри контейнера `api` база доступна как `db:5432`, а не `localhost` (`localhost` в контейнере — сам контейнер).
- Данные базы хранят в **томе** (`volumes`): без него `docker compose down` уничтожит базу вместе с контейнером.
- `depends_on` без условия ждёт только **запуска** контейнера, а не готовности базы внутри него. Условие `service_healthy` ждёт успешного `healthcheck`.
- Секреты в файл не пишут: `${VAR}` подставит значение из окружения или из файла `.env` рядом с `compose.yaml` (его добавляют в `.gitignore`). `${VAR:-значение}` — со значением по умолчанию, `${VAR:?сообщение}` — обязательная переменная.
- `docker compose config` показывает итоговую конфигурацию со всеми подстановками. Удобно, чтобы проверить файл, ничего не запуская.

Порт 8081 на машине выбран, чтобы не мешать приложению, запущенному из IDE на 8080. Учебная база курса занимает 5432, поэтому база этого файла наружу не публикуется: приложению она доступна по имени сервиса.

### Задание

Опиши в [`exercises/compose.yaml`](../exercises/compose.yaml) два сервиса.

**`db`** — PostgreSQL 16:
- своя база, пользователь и пароль;
- данные в именованном томе;
- проверка готовности базы.

**`app`** — приложение главы:
- собирается твоим Dockerfile из шага 1 (контекст сборки — папка главы, где лежит `build/libs/app.jar`);
- доступно на порту 8081 машины;
- работает с профилем `prod` и подключается к базе сервиса `db` с её именем, пользователем и паролем;
- секрет JWT приходит из переменной окружения `JWT_SECRET` и в файл не записан;
- стартует только после того, как база готова;
- у приложения есть своя проверка здоровья через Actuator.

Что должно получиться (тест читает итог `docker compose config`):

| Проверка | Результат |
|---|---|
| `db` | `postgres:16...`, `pg_isready` в healthcheck, том на `/var/lib/postgresql/data` |
| `app.build` | твой Dockerfile, контекст — папка главы |
| `app.ports` | 8081 → 8080 |
| `app.environment` | `SPRING_PROFILES_ACTIVE=prod`, `DB_URL=jdbc:postgresql://db:5432/<база>`, пользователь и пароль как у `db`, `JWT_SECRET` из окружения |
| `app.depends_on.db` | `service_healthy` |
| `app.healthcheck` | обращается к `/actuator/health...` |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*DockerTest.step02*"
```

---

## Урок пройден

```bash
./gradlew :ch12-docker-ops:test
```

Должно быть `passed 7 / 7`. Теперь запусти всё вместе — из папки `chapters/12-docker-ops`:

```bash
JWT_SECRET=compose-secret-compose-secret-compose-01 docker compose -f exercises/compose.yaml up --build -d
```

В PowerShell переменную задают так: `$env:JWT_SECRET="compose-secret-compose-secret-compose-01"`, затем та же команда без префикса.

```bash
docker compose -f exercises/compose.yaml ps
```

```bash
curl localhost:8081/api/stats
```

```bash
docker compose -f exercises/compose.yaml down
```

Сравни с [эталоном](../solutions/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| образ поменьше | итоговая стадия на `...-jre-alpine` |
| быстрые пересборки | слои Spring Boot: `-Djarmode=tools ... extract --layers --launcher` |
| несколько стадий | `FROM ... AS name`, `COPY --from=name` |
| безопасность | `USER` не root, секреты — только через окружение |
| сервисы друг друга | по имени сервиса: `db:5432` |
| дождаться базы | `healthcheck` у базы + `depends_on: condition: service_healthy` |
| данные базы | именованный том |
| проверить compose без запуска | `docker compose config` |

## Почитать глубже (необязательно)

- Spring Boot — Container Images: https://docs.spring.io/spring-boot/reference/packaging/container-images/dockerfiles.html
- Docker — Multi-stage builds: https://docs.docker.com/build/building/multi-stage/
- Docker Compose — Startup order: https://docs.docker.com/compose/how-tos/startup-order/
