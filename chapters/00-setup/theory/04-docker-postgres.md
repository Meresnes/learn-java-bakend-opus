# 4. Docker и PostgreSQL для курса

## Зачем

С главы 05 код будет работать с настоящей БД. Ставить PostgreSQL в систему не нужно: он поднимается одной командой в Docker и так же легко удаляется.

## Запуск

В корне репозитория лежит [`docker-compose.yml`](../../../docker-compose.yml):

```bash
docker compose up -d          # запустить в фоне
docker compose ps             # статус (должно быть healthy)
docker compose logs -f postgres
docker compose down           # остановить (данные сохранятся)
docker compose down -v        # остановить и удалить данные
```

Параметры подключения:

| Параметр | Значение |
|---|---|
| host | `localhost` |
| port | `5432` |
| database | `course` |
| user / password | `course` / `course` |
| JDBC URL | `jdbc:postgresql://localhost:5432/course` |

> Если порт 5432 занят (уже стоит локальный Postgres), поменяй в compose на `"5433:5432"` и используй порт 5433.

## Подключение

**Из консоли контейнера:**
```bash
docker exec -it course-postgres psql -U course -d course
```
Команды psql: `\dt` (таблицы), `\d users` (структура), `\q` (выход).

**Из IntelliJ:** в Community-версии встроенного клиента БД нет. Используй бесплатный **DBeaver** (https://dbeaver.io/) или плагин *Database Navigator*. В IntelliJ Ultimate есть вкладка *Database*.

## Мини-проверка

```sql
CREATE TABLE hello (id SERIAL PRIMARY KEY, msg TEXT NOT NULL);
INSERT INTO hello (msg) VALUES ('Java backend, here I come');
SELECT * FROM hello;
DROP TABLE hello;
```

## Типичные ошибки

- `port is already allocated`: порт занят, см. выше.
- `docker: command not found` / daemon not running: запусти Docker Desktop.
- Изменил пароль в compose, а он не применился: пароль задаётся только при первом создании volume. Нужен `docker compose down -v`.

## Почитать глубже

- Docker Compose — Getting started: https://docs.docker.com/compose/gettingstarted/
- Postgres Docker image: https://hub.docker.com/_/postgres
- PostgreSQL Tutorial: https://www.postgresqltutorial.com/
