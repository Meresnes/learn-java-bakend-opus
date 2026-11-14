// Глава 07: Spring Boot и REST API.
// Запуск приложения: ./gradlew :ch07-spring-boot-rest:bootRun  → http://localhost:8080
plugins {
    id("org.springframework.boot")
}

dependencies {
    // Версии всех библиотек Spring Boot задаёт один BOM — как lock-файл для целого семейства пакетов.
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-web")          // Spring MVC + встроенный Tomcat + Jackson
    "implementation"("org.springframework.boot:spring-boot-starter-validation")   // Bean Validation: @NotBlank, @Email...
    "implementation"("com.fasterxml.jackson.dataformat:jackson-dataformat-xml")   // ответы в XML по заголовку Accept
    "implementation"("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")   // Swagger UI: /swagger-ui.html
    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
}
