// Итоговый проект «Library Hub»: Spring Boot + PostgreSQL + JWT + React.
// Тесты поднимают PostgreSQL через Testcontainers: нужен запущенный Docker Desktop.
// Локальный запуск: docker compose up -d (из корня курса), затем ./gradlew :p04-library-hub:bootRun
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
    "implementation"("org.springframework.boot:spring-boot-starter-data-jpa")
    "implementation"("org.springframework.boot:spring-boot-starter-security")
    "implementation"("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    "implementation"("org.springframework.boot:spring-boot-starter-actuator")
    "implementation"("org.flywaydb:flyway-core")
    "implementation"("org.flywaydb:flyway-database-postgresql")
    "implementation"("com.fasterxml.jackson.dataformat:jackson-dataformat-xml")
    "implementation"("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
    "implementation"("org.mapstruct:mapstruct:1.6.3")
    "annotationProcessor"("org.mapstruct:mapstruct-processor:1.6.3")
    "runtimeOnly"("org.postgresql:postgresql")

    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    "testImplementation"("org.springframework.boot:spring-boot-testcontainers")
    "testImplementation"(platform("org.testcontainers:testcontainers-bom:1.21.4"))
    "testImplementation"("org.testcontainers:junit-jupiter")
    "testImplementation"("org.testcontainers:postgresql")
}

tasks.named<BootJar>("bootJar") {
    archiveFileName.set("app.jar")
}

tasks.named<Test>("test") {
    systemProperty("hub.moduleDir", projectDir.absolutePath)
    systemProperty("hub.srcRoot", srcRoot)
}
