# Образ приложения главы 12 (эталон).
# Сборка из папки главы (chapters/12-docker-ops) после ./gradlew :ch12-docker-ops:bootJar:
#   docker build -f solutions/Dockerfile -t library-status .

# ── Стадия 1: раскладываем jar на слои ─────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS extract
WORKDIR /build
COPY build/libs/app.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

# ── Стадия 2: итоговый образ, только JRE и слои приложения ─────────────────────
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app \
    && mkdir -p /app/exports && chown app:app /app/exports
WORKDIR /app
# Слои от редко меняющихся к часто меняющимся: при правке кода пересобирается только последний.
COPY --from=extract /build/extracted/dependencies/ ./
COPY --from=extract /build/extracted/spring-boot-loader/ ./
COPY --from=extract /build/extracted/snapshot-dependencies/ ./
COPY --from=extract /build/extracted/application/ ./
USER app
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
