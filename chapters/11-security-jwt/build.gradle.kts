// Глава 11: Spring Security и JWT. База не нужна: учётные записи хранятся в памяти.
// Запуск приложения: ./gradlew :ch11-security-jwt:bootRun  → http://localhost:8080
plugins {
    id("org.springframework.boot")
}

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-web")
    "implementation"("org.springframework.boot:spring-boot-starter-validation")
    "implementation"("org.springframework.boot:spring-boot-starter-security")                // фильтры, пароли, роли
    "implementation"("org.springframework.boot:spring-boot-starter-oauth2-resource-server")  // выдача и проверка JWT
    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    "testImplementation"("org.springframework.security:spring-security-test")
}
