// Глава 08: Spring Data JPA, Hibernate, Flyway. Нужен запущенный PostgreSQL: docker compose up -d (из корня проекта).
plugins {
    id("org.springframework.boot")
}

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-data-jpa")   // Spring Data JPA + Hibernate
    "implementation"("org.flywaydb:flyway-core")                                 // миграции схемы базы
    "implementation"("org.flywaydb:flyway-database-postgresql")                  // поддержка PostgreSQL во Flyway
    "runtimeOnly"("org.postgresql:postgresql")                                   // JDBC-драйвер
    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
}
