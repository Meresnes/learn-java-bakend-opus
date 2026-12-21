tasks.withType<JavaCompile>().configureEach { options.release.set(11) }

dependencies {
    "implementation"("com.hazelcast:hazelcast:5.3.6")
    "implementation"("org.apache.activemq:activemq-broker:5.18.6")
}
