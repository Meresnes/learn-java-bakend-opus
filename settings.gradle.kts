rootProject.name = "java-learn-backend"

// Каждая папка chapters/NN-name с файлом build.gradle.kts становится модулем ":chNN-name".
// Пример: chapters/03-streams -> ./gradlew :ch03-streams:test
// Мини-проекты из папки projects/ подключаются так же, с префиксом "p":
// projects/01-library-analyzer -> ./gradlew :p01-library-analyzer:test
fun includeAll(folder: String, prefix: String) {
    file(folder).listFiles()
        ?.filter { it.isDirectory && file("${it.path}/build.gradle.kts").exists() }
        ?.sortedBy { it.name }
        ?.forEach { dir ->
            val name = prefix + dir.name
            include(name)
            project(":$name").projectDir = dir
        }
}

includeAll("chapters", "ch")
includeAll("projects", "p")
