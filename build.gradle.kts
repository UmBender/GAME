import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kover) apply false
}

val ktlintVersion = libs.versions.ktlint.get()
val detektKotlinVersion = libs.versions.detektKotlin.get()

subprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "io.gitlab.arturbosch.detekt")

    extensions.configure<KtlintExtension> {
        version.set(ktlintVersion)
    }

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        source.setFrom(
            "src/main/kotlin",
            "src/test/kotlin",
            "src/androidTest/kotlin",
        )
    }

    // Lean test JVMs (T17, ADR-T17-1): small heap, one fork, one GC thread,
    // only the quick JIT. Slower tests, much less memory and CPU.
    tasks.withType<Test>().configureEach {
        maxHeapSize = "512m"
        maxParallelForks = 1
        jvmArgs("-XX:+UseSerialGC", "-XX:ActiveProcessorCount=1", "-XX:TieredStopAtLevel=1")
    }

    // detekt 1.23.x is compiled against Kotlin 2.0.21 (ADR-T01-1).
    configurations.matching { it.name == "detekt" }.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") {
                useVersion(detektKotlinVersion)
            }
        }
    }
}

// The batch runner's tests (T16, ADR-T16-1): python3 -m unittest on the
// skill, in `check`. Up to date while the skill does not change.
val batchSkill = layout.projectDirectory.dir(".claude/skills/batch-tasks")
val batchToolTestMarker = layout.buildDirectory.file("batchToolTest/passed")
val batchToolTest by tasks.registering(Exec::class) {
    description = "Runs the tests of the batch-tasks runner (python3 -m unittest)."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    inputs
        .files(fileTree(batchSkill) { exclude("**/__pycache__/**") })
        .withPropertyName("skill")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    // TestResources (T17) reads the build settings themselves.
    inputs
        .files("gradle.properties", "build.gradle.kts")
        .withPropertyName("buildSettings")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(batchToolTestMarker).withPropertyName("marker")
    workingDir = layout.projectDirectory.asFile
    commandLine("python3", "-B", "-m", "unittest", "discover", "-s", ".claude/skills/batch-tasks/tests")
    val marker = batchToolTestMarker
    doLast {
        marker.get().asFile.apply {
            parentFile.mkdirs()
            writeText("passed\n")
        }
    }
}

tasks.named("check") { dependsOn(batchToolTest) }
