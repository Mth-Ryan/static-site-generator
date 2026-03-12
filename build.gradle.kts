plugins {
    kotlin("jvm") version "2.3.0"
    id("com.gradleup.shadow") version "9.3.2"
}

group = "com.mthryan"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("org.jetbrains.kotlinx:kotlinx-html:0.12.0")
    implementation("org.commonmark:commonmark:0.27.1")
    implementation("org.commonmark:commonmark-ext-yaml-front-matter:0.27.1")
    implementation("org.jetbrains.kotlin:kotlin-scripting-common:2.2.21")
    implementation("org.jetbrains.kotlin:kotlin-scripting-jvm:2.2.21")
    implementation("org.jetbrains.kotlin:kotlin-scripting-jvm-host:2.2.21")
    implementation("org.jetbrains.kotlin:kotlin-scripting-dependencies:2.2.21")
    implementation("org.jetbrains.kotlin:kotlin-scripting-dependencies-maven:2.2.21")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(24)
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    archiveClassifier.set("")
    manifest {
        attributes(Pair("Main-Class", "com.mthryan.MainKt"))
    }
}