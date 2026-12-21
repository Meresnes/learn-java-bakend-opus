// Gradle работает на JDK 21. Компилятор проверяет доступность API в Java 11.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
}

dependencies {
    "implementation"("org.springframework:spring-jdbc:5.3.39")
    "runtimeOnly"("org.postgresql:postgresql:42.7.7")
    "testImplementation"("org.testcontainers:postgresql:1.21.4")
    "testImplementation"("org.testcontainers:junit-jupiter:1.21.4")
}
