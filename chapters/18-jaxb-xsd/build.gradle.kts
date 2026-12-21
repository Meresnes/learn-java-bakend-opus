tasks.withType<JavaCompile>().configureEach { options.release.set(11) }

dependencies {
    "implementation"("org.glassfish.jaxb:jaxb-runtime:2.3.8")
}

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
