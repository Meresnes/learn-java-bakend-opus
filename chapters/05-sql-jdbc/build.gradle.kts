// Глава 05: SQL и JDBC. Нужен запущенный PostgreSQL: docker compose up -d (из корня проекта).
dependencies {
    "implementation"("org.postgresql:postgresql:42.7.7")   // JDBC-драйвер PostgreSQL
}

// ./gradlew :ch05-sql-jdbc:resetDb — пересоздаёт учебную схему ch05 с исходными данными.
tasks.register<JavaExec>("resetDb") {
    group = "course"
    description = "Пересоздаёт схему ch05 с исходными данными"
    classpath = project.the<SourceSetContainer>()["main"].runtimeClasspath
    mainClass.set("course.ch05.DbSetup")
}
