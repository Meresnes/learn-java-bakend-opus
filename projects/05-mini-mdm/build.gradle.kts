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
    "implementation"("org.apache.cxf:cxf-rt-frontend-jaxrs:3.6.5")
    "implementation"("org.apache.cxf:cxf-rt-transports-http:3.6.5")
    "implementation"("com.fasterxml.jackson.jaxrs:jackson-jaxrs-json-provider:2.17.3")
    "compileOnly"("javax.servlet:javax.servlet-api:4.0.1")
    "implementation"("com.hazelcast:hazelcast:5.3.6")
    "implementation"("org.apache.activemq:activemq-broker:5.18.6")
    "implementation"("org.glassfish.jaxb:jaxb-runtime:2.3.8")
    "implementation"("com.fasterxml.jackson.core:jackson-databind:2.17.3")
    "implementation"("org.postgresql:postgresql:42.7.7")
    "testImplementation"("org.testcontainers:postgresql:1.21.4")
}

apply(plugin = "war")
tasks.named<Test>("test") {
    dependsOn("war")
    systemProperty("war", tasks.named<War>("war").get().archiveFile.get().asFile)
}
tasks.named<War>("war") { archiveFileName.set("mdm.war") }
val xjc by configurations.creating
dependencies { xjc("org.glassfish.jaxb:jaxb-xjc:2.3.8") }
val generated = layout.buildDirectory.dir("generated/sources/catalog")
val generateCatalog by tasks.registering(JavaExec::class) {
    val schema = file("shared/src/main/resources/catalog.xsd")
    inputs.file(schema)
    outputs.dir(generated)
    classpath = xjc
    mainClass.set("com.sun.tools.xjc.XJCFacade")
    doFirst { generated.get().asFile.mkdirs() }
    args("-no-header", "-p", "course.xml", "-d", generated.get().asFile, schema)
}
the<SourceSetContainer>()["main"].java.srcDir(generateCatalog)
tasks.named("compileJava") { dependsOn(generateCatalog) }
