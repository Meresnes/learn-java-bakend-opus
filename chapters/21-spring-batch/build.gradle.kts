tasks.withType<JavaCompile>().configureEach { options.release.set(11) }

dependencies {
    "implementation"("org.springframework.batch:spring-batch-core:4.3.10")
    "implementation"("org.springframework:spring-jdbc:5.3.39")
    "implementation"("org.springframework:spring-context:5.3.39")
    "implementation"("org.springframework:spring-tx:5.3.39")
    "implementation"("org.springframework:spring-aop:5.3.39")
    "implementation"("org.springframework:spring-beans:5.3.39")
    "implementation"("org.springframework:spring-core:5.3.39")
    "implementation"("org.springframework:spring-expression:5.3.39")
    "testImplementation"("org.testcontainers:postgresql:1.21.4")
    "testImplementation"("org.postgresql:postgresql:42.7.7")
}
