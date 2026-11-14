# Урок 2. Actuator: здоровье приложения

Приложение на сервере работает без присмотра. Оркестратор (Docker, Kubernetes) и мониторинг должны узнавать, живо ли оно и готово ли принимать запросы. Для этого в Spring Boot есть **Actuator** — набор служебных адресов. В уроке 2 шага: открыть нужные адреса и добавить свою проверку здоровья.

## Как проходить урок

- Настройки: раздел `management` в [`application.yml`](../exercises/src/main/resources/application.yml).
- Код: [`health/StorageHealthIndicator.java`](../exercises/src/main/java/course/ch12/health/StorageHealthIndicator.java).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ActuatorTest.java`](../exercises/src/test/java/course/ch12/ActuatorTest.java).

---

## Шаг 1. Служебные адреса

### Теория

Стартер `spring-boot-starter-actuator` уже подключён. Он добавляет адреса `/actuator/*`:

| Адрес | Что показывает |
|---|---|
| `/actuator/health` | здоровье: `UP` / `DOWN` и состояние компонентов (база, диск...) |
| `/actuator/health/liveness` | жив ли процесс: если нет — перезапустить |
| `/actuator/health/readiness` | готов ли принимать запросы: если нет — не слать трафик |
| `/actuator/info` | сведения о приложении: версия, описание |
| `/actuator/env`, `/actuator/beans`, `/actuator/configprops` | вся конфигурация, бины, настройки |

Последние адреса полезны при отладке, но **опасны** снаружи: в них видна вся конфигурация. Поэтому по HTTP по умолчанию открыт только `health`, а остальное включают явно и поштучно:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, info, metrics      # только перечисленные
  endpoint:
    health:
      show-details: always                  # подробности компонентов; в реальном проекте — when-authorized
      probes:
        enabled: true                       # /actuator/health/liveness и /readiness
  info:
    env:
      enabled: true                         # показывать в /info настройки info.*

info:
  app:
    version: 1.2.0
```

Компоненты health Spring Boot добавляет сам: подключён `DataSource` — появляется `db` (проверочный запрос к базе), есть диск — `diskSpace`. Итоговый статус — `DOWN`, если `DOWN` хоть один компонент; тогда `/actuator/health` отвечает **503**, и балансировщик перестаёт слать на этот экземпляр запросы.

**Liveness и readiness** — разные вопросы. Приложение прогревает кеш: живо, но не готово. База недоступна: перезапуск не поможет, но и запросы слать бессмысленно. В Kubernetes и в `healthcheck` Docker используют именно их.

### Задание

Настрой Actuator в `application.yml`:

- по HTTP доступны только `health` и `info`;
- `health` показывает подробности компонентов и отдельные проверки liveness и readiness;
- `info` показывает название приложения из `app.name` в поле `app.name` и короткое описание.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /actuator/health` | 200, `UP`, компонент `db` — `UP` с базой `PostgreSQL` |
| `GET /actuator/health/liveness`, `/readiness` | 200, `UP` |
| `GET /actuator/info` | 200, `{"app": {"name": "Library", ...}}` |
| `GET /actuator/env`, `/beans`, `/configprops` | 404 |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*ActuatorTest.step01*"
```

---

## Шаг 2. Своя проверка здоровья

### Теория

Приложению может быть нужно то, о чём Spring не знает: папка для файлов, внешний сервис, очередь. Свою проверку добавляют бином `HealthIndicator`:

```java
@Component
public class PaymentGatewayHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return gateway.ping()
                ? Health.up().withDetail("url", gateway.url()).build()
                : Health.down().withDetail("url", gateway.url()).withDetail("error", "no response").build();
    }
}
```

- имя компонента берётся из имени бина без `HealthIndicator`: `PaymentGatewayHealthIndicator` → `paymentGateway`;
- `health()` вызывается при каждом запросе к `/actuator/health`, поэтому проверка должна быть быстрой;
- подробности (`withDetail`) помогают понять причину `DOWN`, но секретов в них быть не должно.

### Задание

Реализуй [`StorageHealthIndicator`](../exercises/src/main/java/course/ch12/health/StorageHealthIndicator.java) — компонент здоровья `storage`:

- `UP`, если папка выгрузок из `AppProperties` существует и в неё можно писать; в подробностях — полный путь к папке (`path`);
- иначе `DOWN`, в подробностях путь и описание проблемы;
- папка проверяется при каждом запросе к health, а не один раз при старте.

Что должно получиться:

| Ситуация | `GET /actuator/health` |
|---|---|
| папка есть | 200, `components.storage.status` = `UP`, `details.path` — полный путь |
| папку переместили | 503, общий статус `DOWN`, `storage` — `DOWN`, `db` по-прежнему `UP` |
| папку вернули | снова 200 |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*ActuatorTest.step02*"
```

---

## Урок пройден

```bash
./gradlew :ch12-docker-ops:test --tests "*ActuatorTest"
```

Сравни с [эталоном](../solutions/src/main/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| какие адреса открыть | `management.endpoints.web.exposure.include` |
| подробности health | `management.endpoint.health.show-details` |
| liveness / readiness | `management.endpoint.health.probes.enabled: true` |
| данные в `/info` | `management.info.env.enabled: true` + `info.*` |
| своя проверка | бин `HealthIndicator` |
| что-то `DOWN` | `/actuator/health` отвечает 503 |

## Почитать глубже (необязательно)

- Spring Boot — Actuator Endpoints: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html
- Spring Boot — Kubernetes Probes: https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.kubernetes-probes
