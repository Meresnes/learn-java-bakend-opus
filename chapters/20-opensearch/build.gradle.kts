tasks.withType<JavaCompile>().configureEach { options.release.set(11) }

dependencies {
    "implementation"("com.fasterxml.jackson.core:jackson-databind:2.17.3")
    "testImplementation"("org.testcontainers:postgresql:1.21.4")
    "testImplementation"("org.postgresql:postgresql:42.7.7")
}
