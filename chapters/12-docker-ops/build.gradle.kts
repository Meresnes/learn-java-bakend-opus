// Глава 12: Docker и эксплуатация. Нужен запущенный Docker Desktop:
// тесты поднимают PostgreSQL через Testcontainers, а в уроке 3 собирают и запускают твой образ.
// Запуск приложения локально: docker compose up -d (из корня курса), затем ./gradlew :ch12-docker-ops:bootRun
import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    id("org.springframework.boot")
}

val useSolutions = providers.gradleProperty("solutions").isPresent
val srcRoot = if (useSolutions) "solutions" else "exercises"

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-web")
    "implementation"("org.springframework.boot:spring-boot-starter-validation")
    "implementation"("org.springframework.boot:spring-boot-starter-actuator")     // /actuator/health, /actuator/info
    "implementation"("org.springframework.boot:spring-boot-starter-jdbc")
    "implementation"("org.flywaydb:flyway-core")
    "implementation"("org.flywaydb:flyway-database-postgresql")
    "runtimeOnly"("org.postgresql:postgresql")

    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    "testImplementation"("org.springframework.boot:spring-boot-testcontainers")
    "testImplementation"(platform("org.testcontainers:testcontainers-bom:1.21.4"))
    "testImplementation"("org.testcontainers:junit-jupiter")
    "testImplementation"("org.testcontainers:postgresql")
}

// Готовый к запуску jar с понятным именем: build/libs/app.jar. Его копирует в образ твой Dockerfile.
tasks.named<BootJar>("bootJar") {
    archiveFileName.set("app.jar")
}

tasks.named<Test>("test") {
    dependsOn("bootJar")
    systemProperty("ch12.moduleDir", projectDir.absolutePath)
    systemProperty("ch12.srcRoot", srcRoot)
}
