// Глава 09: архитектура и паттерны. Чистая Java, без Spring и базы.
dependencies {
    // MapStruct: генерирует код перекладывания объектов во время компиляции (урок 2).
    "implementation"("org.mapstruct:mapstruct:1.6.3")
    "annotationProcessor"("org.mapstruct:mapstruct-processor:1.6.3")
    // ArchUnit: проверяет зависимости между пакетами прямо в тестах (урок 1).
    "testImplementation"("com.tngtech.archunit:archunit:1.4.1")
}
