// Глава 13: интеграция с React. База не нужна: книги и пользователи хранятся в памяти.
// Бэкенд:  ./gradlew :ch13-react-integration:bootRun   → http://localhost:8080/swagger-ui.html
// Фронтенд: cd chapters/13-react-integration/frontend && npm install && npm run dev → http://localhost:5173
plugins {
    id("org.springframework.boot")
}

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-web")
    "implementation"("org.springframework.boot:spring-boot-starter-validation")
    "implementation"("org.springframework.boot:spring-boot-starter-security")
    "implementation"("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    "implementation"("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
}

// ./gradlew :ch13-react-integration:exportOpenApi — сохраняет контракт API в frontend/openapi.json.
// Из него фронтенд генерирует типы TypeScript: npm run gen:api (урок 2, шаг 1).
tasks.register<JavaExec>("exportOpenApi") {
    group = "course"
    description = "Сохраняет OpenAPI-описание API в frontend/openapi.json"
    classpath = project.the<SourceSetContainer>()["main"].runtimeClasspath
    mainClass.set("course.ch13.tools.OpenApiExport")
    args(file("frontend/openapi.json").absolutePath)
}
