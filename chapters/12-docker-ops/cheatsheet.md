# Шпаргалка · Глава 12

## Профили и окружение

```yaml
# application.yml
spring:
  profiles:
    default: dev

# application-prod.yml
spring:
  datasource:
    url: ${DB_URL}
    password: ${DB_PASSWORD}
app:
  export-dir: ${EXPORT_DIR:/app/exports}
```

```bash
SPRING_PROFILES_ACTIVE=prod DB_URL=... java -jar app.jar
```

## Настройки в record

```java
@ConfigurationProperties("app")
@Validated
public record AppProperties(@NotBlank String name, @Min(1) int limit, @NotNull Path dir) { }
```

## Логи и MDC

```java
private static final Logger log = LoggerFactory.getLogger(X.class);
log.info("Order {} paid", id);

MDC.put("requestId", id);
try { chain.doFilter(req, res); } finally { MDC.remove("requestId"); }
```

```yaml
logging:
  pattern:
    correlation: "[%X{requestId:-}] "
  level:
    com.example: debug
```

## Actuator

```yaml
management:
  endpoints.web.exposure.include: health, info
  endpoint.health:
    show-details: always
    probes.enabled: true
  info.env.enabled: true
info:
  app:
    name: ${app.name}
```

```java
@Component
public class DiskHealthIndicator implements HealthIndicator {
    public Health health() { return Health.up().withDetail("path", path).build(); }
}
```

## Dockerfile

```dockerfile
FROM eclipse-temurin:21-jre-alpine AS extract
WORKDIR /build
COPY build/libs/app.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=extract /build/extracted/dependencies/ ./
COPY --from=extract /build/extracted/spring-boot-loader/ ./
COPY --from=extract /build/extracted/snapshot-dependencies/ ./
COPY --from=extract /build/extracted/application/ ./
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
```

## compose.yaml

```yaml
services:
  db:
    image: postgres:16-alpine
    environment: { POSTGRES_DB: app, POSTGRES_USER: app, POSTGRES_PASSWORD: ${DB_PASSWORD:-app} }
    volumes: [ "db-data:/var/lib/postgresql/data" ]
    healthcheck: { test: ["CMD-SHELL", "pg_isready -U app -d app"], interval: 5s, retries: 10 }
  app:
    build: { context: .., dockerfile: app/Dockerfile }
    ports: [ "8081:8080" ]
    environment:
      DB_URL: jdbc:postgresql://db:5432/app
      JWT_SECRET: ${JWT_SECRET:?required}
    depends_on: { db: { condition: service_healthy } }
volumes:
  db-data:
```

## Команды

```bash
docker build -f Dockerfile -t app .
docker run -p 8080:8080 -e KEY=value app
docker compose up --build -d
docker compose ps
docker compose logs -f app
docker compose config
docker compose down        # -v удалит и тома
```
