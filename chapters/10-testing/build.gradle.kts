import java.io.OutputStream

// Глава 10: тестирование. В этой главе ты пишешь ТЕСТЫ, а проверка смотрит, ловят ли они ошибки.
// Для урока 4 нужен запущенный Docker Desktop: Testcontainers сам поднимет PostgreSQL в контейнере.
plugins {
    id("org.springframework.boot")
}

val useSolutions = providers.gradleProperty("solutions").isPresent
val srcRoot = if (useSolutions) "solutions" else "exercises"
val sourceSets = the<SourceSetContainer>()

// Твои тесты лежат в exercises/src/test, проверки главы — в shared/src/test.
sourceSets.named("test") {
    java.setSrcDirs(listOf("$srcRoot/src/test/java", "shared/src/test/java"))
    resources.setSrcDirs(listOf("$srcRoot/src/test/resources", "shared/src/test/resources"))
}

dependencies {
    "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.7"))
    "implementation"("org.springframework.boot:spring-boot-starter-web")
    "implementation"("org.springframework.boot:spring-boot-starter-validation")
    "implementation"("org.springframework.boot:spring-boot-starter-data-jpa")
    "implementation"("org.flywaydb:flyway-core")
    "implementation"("org.flywaydb:flyway-database-postgresql")
    "runtimeOnly"("org.postgresql:postgresql")

    "testImplementation"("org.springframework.boot:spring-boot-starter-test")       // JUnit, AssertJ, Mockito, MockMvc
    "testImplementation"("org.springframework.boot:spring-boot-testcontainers")     // @ServiceConnection
    // 1.21.4+ нужна для Docker Engine 29 и новее.
    "testImplementation"(platform("org.testcontainers:testcontainers-bom:1.21.4"))
    "testImplementation"("org.testcontainers:junit-jupiter")
    "testImplementation"("org.testcontainers:postgresql")
    "testRuntimeOnly"("org.junit.platform:junit-platform-console")
}

// ─────────────────────────────────────────────────────────────────────────────
// Как проверяются твои тесты (менять не нужно).
//
// 1. Задача studentTests запускает твои тесты на правильном коде из shared/: они должны пройти.
// 2. Для каждой папки mutants/<id> собирается «мутант» — копия класса с намеренной ошибкой —
//    и твой тест-класс (имя в файле mutants/<id>/TARGET) запускается на ней: он должен упасть.
// 3. Задача test запускает проверки главы (shared/src/test/.../check), которые читают отчёты 1 и 2.
// ─────────────────────────────────────────────────────────────────────────────
val mainSet = sourceSets.getByName("main")
val testSet = sourceSets.getByName("test")
val reportsRoot = layout.buildDirectory.dir("ch10-reports").get().asFile

fun JavaExec.junitConsole(reportsDir: File, selectors: List<String>) {
    mainClass.set("org.junit.platform.console.ConsoleLauncher")
    isIgnoreExitValue = true            // упавшие тесты здесь — нормальный результат, их разбирают проверки
    jvmArgs("-Dfile.encoding=UTF-8")
    args(listOf("execute", "--disable-banner", "--details=none", "--reports-dir=${reportsDir.absolutePath}") + selectors)
    doFirst { reportsDir.deleteRecursively() }
    // Вывод твоих тестов не нужен в консоли: итог покажут проверки.
    standardOutput = OutputStream.nullOutputStream()
    errorOutput = OutputStream.nullOutputStream()
}

val studentTests = tasks.register<JavaExec>("studentTests") {
    group = "course"
    description = "Запускает твои тесты на правильном коде"
    dependsOn("testClasses")
    classpath = testSet.runtimeClasspath
    junitConsole(reportsRoot.resolve("original"), listOf("--select-package=course.ch10", "--exclude-package=course.ch10.check"))
}

val mutantRuns = file("mutants").listFiles().orEmpty().filter { it.isDirectory }.sortedBy { it.name }.map { dir ->
    val id = dir.name
    val key = id.replace('-', '_')
    val mutantSet = sourceSets.create("mutant_$key") {
        java.setSrcDirs(listOf(dir.resolve("java")))
        resources.setSrcDirs(emptyList<File>())
        compileClasspath = mainSet.output + mainSet.compileClasspath
    }
    val target = dir.resolve("TARGET").readText().trim()
    tasks.register<JavaExec>("mutant_$key") {
        group = "course"
        description = "Запускает $target на мутанте $id"
        dependsOn(mutantSet.classesTaskName, "testClasses")
        classpath = mutantSet.output + testSet.runtimeClasspath      // класс мутанта раньше настоящего
        junitConsole(reportsRoot.resolve("mutants/$id"), listOf("--select-class=$target"))
    }
}

tasks.named<Test>("test") {
    dependsOn(studentTests, mutantRuns)
    include("course/ch10/check/**")
    systemProperty("ch10.reports", reportsRoot.absolutePath)
}
