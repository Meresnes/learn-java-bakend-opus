# 1. JDK, IntelliJ IDEA и Gradle

## Зачем

Чтобы писать и запускать Java-код, нужны три вещи: **JDK** (компилятор + JVM), **IDE** (IntelliJ, де-факто стандарт для Java) и **сборщик** (Gradle), который качает библиотеки, компилирует и запускает тесты.

## Аналогия из JS-мира

| JS/TS | Java |
|---|---|
| Node.js (runtime) | JVM (входит в JDK) |
| `tsc` | `javac` (компилятор, входит в JDK) |
| npm / yarn / pnpm | Gradle (или Maven) |
| `package.json` | `build.gradle.kts` |
| `node_modules/` | `~/.gradle/caches/` (общий кэш на всю машину) |
| `npm run test` | `./gradlew test` |
| `npm run build` | `./gradlew build` |
| `npm run dev` | `./gradlew bootRun` (для Spring Boot) |
| npmjs.com | Maven Central (search.maven.org) |
| `nvm` | SDKMAN / IntelliJ «Download JDK» |
| монорепо с workspaces | multi-project build (`settings.gradle.kts` + `include(...)`) |

## Установка

1. **IntelliJ IDEA Community** — https://www.jetbrains.com/idea/download/
2. **JDK 21.** Проще всего через IntelliJ: *File → Project Structure → SDK → Add SDK → Download JDK → версия 21* (любой вендор: Temurin, Microsoft, Corretto).
   Альтернатива: https://adoptium.net/ (Temurin 21 LTS).
3. **JAVA_HOME** (нужен для запуска `gradlew` из терминала). В Windows: *Параметры → Система → О системе → Дополнительные параметры → Переменные среды*:
   - `JAVA_HOME = C:\Users\<ты>\.jdks\<папка-jdk-21>`
   - в `Path` добавить `%JAVA_HOME%\bin`

   Проверка в новом терминале:
   ```bash
   java -version
   ```

## Открываем курс

*File → Open →* папка `java-learn-backend-opus` → *Open as Gradle project*. IntelliJ сам скачает Gradle (через wrapper) и библиотеки.
Если IntelliJ спросит JDK для Gradle: *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM = 21*.

## Как устроен этот репозиторий

```
build.gradle.kts           общие настройки для всех глав (Java 21, JUnit, AssertJ)
settings.gradle.kts        автоматически подключает каждую папку chapters/NN-name как модуль :chNN-name
chapters/00-setup/
  exercises/src/main/java  ТВОЙ код (задачи с TODO)
  exercises/src/test/java  тесты, которые проверяют задачи (не меняй их)
  solutions/src/main/java  эталонные решения
```

Структура `src/main/java` и `src/test/java` — стандарт Java-мира (Maven Standard Directory Layout). Его используют все: Gradle, Maven, Spring Boot.

## Основные команды

```bash
./gradlew :ch00-setup:test                # проверить свои решения главы 00
./gradlew :ch00-setup:test -Psolutions    # прогнать те же тесты на эталоне
./gradlew :ch00-setup:test --tests "*Warmup*"   # только один тестовый класс
./gradlew test                            # все главы сразу
./gradlew clean                           # удалить build/ (как rm -rf dist)
```

В Windows PowerShell — `.\gradlew.bat ...` или просто `./gradlew ...` в Git Bash.

## Анатомия build.gradle.kts

```kotlin
plugins {
    java                                   // умеет компилировать Java
}

repositories { mavenCentral() }            // откуда качать (как registry в .npmrc)

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.19.2")  // dependencies
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")           // devDependencies (только для тестов)
}
```

Координаты зависимости: `group:artifact:version`, например `org.postgresql:postgresql:42.7.7`.

## Типичные ошибки

- **`JAVA_HOME is not set`** при запуске `gradlew`: не задан JAVA_HOME или терминал открыт до его установки.
- **Красный код в IntelliJ, хотя всё правильно**: нажми *Reload All Gradle Projects* (иконка слона в правой панели Gradle).
- **Изменение тестов, чтобы они прошли**: тесты — это ТЗ, их не трогаем.
- **Запуск `main` вместо тестов**: в этом курсе проверка идёт через тесты.

## Практика

1. Установи JDK 21 и IntelliJ, открой проект.
2. Выполни `./gradlew :ch00-setup:test`. Ты увидишь много красных тестов и строку вида
   `==== [EXERCISES] ch00-setup: passed 1 / 29 ====` и `BUILD FAILED` (один тест проходит случайно, на коде с багом). Это нормально: дальше ты их «зажжёшь».
3. Выполни `./gradlew :ch00-setup:test -Psolutions`. Всё зелёное, значит окружение работает.

## Почитать глубже

- Dev.java — Getting Started: https://dev.java/learn/getting-started/
- Gradle — Building Java Applications: https://docs.gradle.org/current/samples/sample_building_java_applications.html
- IntelliJ IDEA — Gradle: https://www.jetbrains.com/help/idea/gradle.html
