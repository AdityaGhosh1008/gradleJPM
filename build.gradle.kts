plugins {
    java
    application
}

group = "com.supernova"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")
    implementation("org.apache.commons:commons-cli:1.5.0")
    testImplementation("junit:junit:4.13.2")
}

application {
    mainClass.set("com.supernova.orchestrator.Main")
}

tasks.jar {
    manifest {
        attributes("Main-Class" to "com.supernova.orchestrator.Main")
    }
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}

tasks.withType<JavaCompile> {
    options.fork = true
    options.forkOptions.jvmArgs.addAll(listOf("-Djava.awt.headless=true"))
}
