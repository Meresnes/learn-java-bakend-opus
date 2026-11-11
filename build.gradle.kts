import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

// Версии плагинов для глав со Spring (подключаются в build.gradle.kts конкретной главы).
plugins {
    id("org.springframework.boot") version "3.5.7" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

/**
 * Режим проверки:
 *   ./gradlew :ch01-oop-core:test               -> тесты на ТВОЁМ коде (exercises/src/main)
 *   ./gradlew :ch01-oop-core:test -Psolutions   -> те же тесты на эталоне (solutions/src/main)
 */
val useSolutions = providers.gradleProperty("solutions").isPresent

subprojects {
    apply(plugin = "java")

    group = "course"
    version = "1.0"

    repositories { mavenCentral() }

    extensions.configure<JavaPluginExtension> {
        toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
    }

    val srcRoot = if (useSolutions) "solutions" else "exercises"

    extensions.configure<SourceSetContainer> {
        named("main") {
            // shared/ — готовый вспомогательный код главы, общий для exercises и solutions.
            java.setSrcDirs(listOf("$srcRoot/src/main/java", "shared/src/main/java"))
            resources.setSrcDirs(listOf("$srcRoot/src/main/resources", "shared/src/main/resources"))
        }
        named("test") {
            java.setSrcDirs(listOf("exercises/src/test/java"))
            resources.setSrcDirs(listOf("exercises/src/test/resources"))
        }
    }

    dependencies {
        "testImplementation"(platform("org.junit:junit-bom:5.13.4"))
        "testImplementation"("org.junit.jupiter:junit-jupiter")
        "testImplementation"("org.assertj:assertj-core:3.27.6")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // Тесты всегда перезапускаются, чтобы видеть актуальный прогресс.
        outputs.upToDateWhen { false }
        systemProperty("file.encoding", "UTF-8")
        // Задачи выводятся по порядку: «Задача 1», «Задача 2», ...
        systemProperty("junit.jupiter.testclass.order.default", "org.junit.jupiter.api.ClassOrderer\$DisplayName")
        systemProperty("junit.jupiter.testmethod.order.default", "org.junit.jupiter.api.MethodOrderer\$DisplayName")
        testLogging {
            events(TestLogEvent.PASSED, TestLogEvent.FAILED, TestLogEvent.SKIPPED)
            // FULL без стектрейса: видно сообщение-подсказку из теста, но нет простыни "at ...".
            exceptionFormat = TestExceptionFormat.FULL
            showStackTraces = false
            showCauses = false
            showStandardStreams = false
        }
        val moduleName = project.name
        // Итог в стиле freeCodeCamp: сколько задач уже решено.
        addTestListener(object : TestListener {
            override fun beforeSuite(suite: TestDescriptor) {}
            override fun beforeTest(testDescriptor: TestDescriptor) {}
            override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {}
            override fun afterSuite(suite: TestDescriptor, result: TestResult) {
                if (suite.parent == null) {
                    val mode = if (useSolutions) "SOLUTIONS" else "EXERCISES"
                    println()
                    println("==== [$mode] $moduleName: passed ${result.successfulTestCount} / ${result.testCount}" +
                            (if (result.failedTestCount > 0) "  (failed: ${result.failedTestCount})" else "  -- all green!") +
                            " ====")
                }
            }
        })
    }
}
