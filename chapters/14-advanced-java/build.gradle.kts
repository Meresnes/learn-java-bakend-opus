// Gradle работает на JDK 21. Компилятор проверяет доступность API в Java 11.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
}
