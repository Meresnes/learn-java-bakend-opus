tasks.withType<JavaCompile>().configureEach { options.release.set(11) }

dependencies {
    "implementation"("org.apache.cxf:cxf-rt-frontend-jaxrs:3.6.5")
    "implementation"("org.apache.cxf:cxf-rt-transports-http:3.6.5")
    "implementation"("com.fasterxml.jackson.jaxrs:jackson-jaxrs-json-provider:2.17.3")
    "compileOnly"("javax.servlet:javax.servlet-api:4.0.1")
    "testImplementation"("org.apache.tomcat.embed:tomcat-embed-core:9.0.102")
}

apply(from = "web.gradle")
tasks.named<Test>("test") {
    dependsOn("war")
    systemProperty("war", tasks.named<War>("war").get().archiveFile.get().asFile)
}
