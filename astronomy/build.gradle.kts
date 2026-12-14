plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    testImplementation(libs.junit)
}

tasks.named<Test>("test") {
    exclude("**/Sgp4StrictDeepSpaceTest.*")
}

tasks.register<Test>("verifySgp4") {
    group = "verification"
    description = "Runs strict SGP4 Deep-Space verification against Vallado tcppver.out benchmark."
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    include("**/Sgp4StrictDeepSpaceTest.*")
}
