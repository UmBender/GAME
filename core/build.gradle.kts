import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm")
    alias(libs.plugins.kover)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
        jvmTarget.set(JvmTarget.JVM_21)
        // Interface defaults (Game.levelRule) compile to JVM default methods
        // only: no DefaultImpls bridges for Java callers, which core has none of.
        jvmDefault.set(JvmDefaultMode.NO_COMPATIBILITY)
    }
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.kotest.assertions)
    testImplementation(libs.kotest.property)
    testImplementation(libs.coroutines.core)
}

val fuzz = providers.gradleProperty("fuzz").isPresent
val propSeed = providers.gradleProperty("propSeed").orNull
val repoRoot = rootDir

tasks.test {
    useJUnitPlatform()
    systemProperty("game.rootDir", repoRoot.absolutePath)
    systemProperty("game.fuzz", fuzz.toString())
    if (propSeed != null) systemProperty("game.propSeed", propSeed)
    // PurityTest, FocusedTest and ModuleBoundaryTest read these files.
    inputs
        .files(
            fileTree(repoRoot) {
                include("core/src/**", "app/src/**", "core/build.gradle.kts")
            },
        ).withPropertyName("scannedSources")
    if (fuzz) {
        outputs.upToDateWhen { false }
        testLogging.showStandardStreams = true
    }
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

// Coverage only goes up (AGENTS.md): raise when it rises, lowering needs an ADR.
kover {
    reports {
        verify {
            rule {
                minBound(100)
            }
        }
    }
}
