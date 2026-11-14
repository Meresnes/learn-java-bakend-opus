// Глава 04: Jackson для JSON и XML.
dependencies {
    // platform(...) задаёт согласованные версии всех модулей Jackson (аналог одной версии на семейство пакетов в npm).
    "implementation"(platform("com.fasterxml.jackson:jackson-bom:2.19.2"))
    "implementation"("com.fasterxml.jackson.core:jackson-databind")            // JSON
    "implementation"("com.fasterxml.jackson.dataformat:jackson-dataformat-xml") // XML
    "implementation"("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")  // LocalDate и другие типы java.time
}
