// Мини-проект 3: REST API «Каталог» на Spring Boot + JPA + Flyway.
// Нужен запущенный PostgreSQL: docker compose up -d (из корня проекта).
// Запуск приложения: ./gradlew :p03-catalog-api:bootRun  → http://localhost:8080/swagger-ui.html
plugins {
    id("org.springframework.boot")
}

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-web")
    "implementation"("org.springframework.boot:spring-boot-starter-validation")
    "implementation"("org.springframework.boot:spring-boot-starter-data-jpa")
    "implementation"("org.flywaydb:flyway-core")
    "implementation"("org.flywaydb:flyway-database-postgresql")
    "implementation"("com.fasterxml.jackson.dataformat:jackson-dataformat-xml")
    "implementation"("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
    "runtimeOnly"("org.postgresql:postgresql")

    // MapStruct по желанию (глава 09): эталон обходится ручным маппером.
    "implementation"("org.mapstruct:mapstruct:1.6.3")
    "annotationProcessor"("org.mapstruct:mapstruct-processor:1.6.3")

    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    "testImplementation"("com.tngtech.archunit:archunit:1.4.1")
}
