val ktlint =
    configurations.create("ktlint") {
        isCanBeConsumed = false
        isCanBeResolved = true
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
            attribute(
                TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
                objects.named(TargetJvmEnvironment.STANDARD_JVM)
            )
        }
    }

dependencies {
    // additional 3rd party ruleset(s) can be added to the ktlint configuration; ktlint picks them up from the classpath
    ktlint(
        rootProject.extensions
            .getByType<VersionCatalogsExtension>()
            .named("libs")
            .findLibrary("ktlint-cli")
            .get()
    )
}

// see https://ktlint.github.io/ktlint/latest/install/cli/#command-line-usage for more information
tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "Check Kotlin code style."
    classpath = ktlint
    mainClass = "io.github.ktlint.core.Main"
    args(
        "src/**/*.kt",
        "buildSrc/**/*.kt",
        "convention-plugin-multiplatform/**/*.kt",
        "convention-plugin-test-option",
        "**.kts",
        "!**/build/**"
    )
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Fix Kotlin code style deviations."
    classpath = ktlint
    mainClass = "io.github.ktlint.core.Main"
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args(
        "-F",
        "src/**/*.kt",
        "buildSrc/**/*.kt",
        "convention-plugin-multiplatform/**/*.kt",
        "convention-plugin-test-option/**/*.kt",
        "**.kts",
        "!**/build/**"
    )
}
