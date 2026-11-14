// Мини-проект 2: справочник книг в PostgreSQL + обмен XML.
// Нужен запущенный PostgreSQL: docker compose up -d (из корня проекта).
plugins {
    application
}

dependencies {
    "implementation"("org.postgresql:postgresql:42.7.7")
    "implementation"(platform("com.fasterxml.jackson:jackson-bom:2.19.2"))
    "implementation"("com.fasterxml.jackson.dataformat:jackson-dataformat-xml")
    "implementation"("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
}

application {
    mainClass.set("project02.App")
}

// ./gradlew :p02-catalog-exchange:resetDb — пересоздаёт схему p02 по твоему schema.sql и заполняет данными.
tasks.register<JavaExec>("resetDb") {
    group = "course"
    description = "Пересоздаёт схему p02 с исходными данными"
    classpath = project.the<SourceSetContainer>()["main"].runtimeClasspath
    mainClass.set("project02.DbSetup")
}
