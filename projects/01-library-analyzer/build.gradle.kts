// Мини-проект 1: чистая Java. Плагин application добавляет задачу run:
//   ./gradlew :p01-library-analyzer:run --args="data top-books 3"
plugins {
    application
}

application {
    mainClass.set("project01.App")
}
