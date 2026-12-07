plugins {
    kotlin("jvm") version "2.4.21"
    application
}

repositories {
    mavenCentral()
}

val detektCli = configurations.create("detektCli")

dependencies {
    implementation("tools.aqua:z3-turnkey:5.3.3")
    add(detektCli.name, "io.gitlab.arturbosch.detekt:detekt-cli:1.23.8")
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("aoc.MainKt")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    inputs.files(fileTree("data") { include("**/*.txt") })
        .withPropertyName("puzzleInputs")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
    }
}

val detekt = tasks.register<JavaExec>("detekt") {
    group = "verification"
    description = "Run stable detekt with an explicit JVM target, independent of the host JDK."
    classpath = detektCli
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    })
    mainClass.set("io.gitlab.arturbosch.detekt.cli.Main")
    args(
        "--input", "src/main/kotlin,src/test/kotlin",
        "--config", "detekt-config.yml",
        "--build-upon-default-config",
        "--jvm-target", "21",
        "--report", "html:build/reports/detekt/detekt.html",
    )
    inputs.files(fileTree("src") { include("**/*.kt") }, "detekt-config.yml")
    outputs.file(layout.buildDirectory.file("reports/detekt/detekt.html"))
}

val testCli = tasks.register<Exec>("testCli") {
    group = "verification"
    description = "Test the CLI in isolated temporary projects without invoking Gradle."
    commandLine("bash", "scripts/test_cli.sh")
    inputs.files("aoc", "run_all_days.sh", "scripts/test_cli.sh")
}

tasks.check {
    dependsOn(detekt, testCli)
}
