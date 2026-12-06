/*
 * Copyright 2024 amoseui (Amos Lim)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.kotlinCompose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.googleServices) apply false
    alias(libs.plugins.firebaseCrashlytics) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.qodana)
    alias(libs.plugins.io.gitlab.arturbosch.detekt)
}

subprojects {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions.optIn.addAll("kotlinx.coroutines.ExperimentalCoroutinesApi", "kotlin.time.ExperimentalTime")
    }

    plugins.withId("jacoco") {
        tasks.withType<Test>().configureEach {
            extensions.configure<JacocoTaskExtension> {
                // Robolectric loads application classes without a code source.
                isIncludeNoLocationClasses = true
                excludes = listOf("jdk.internal.*")
            }
        }
    }

    apply(plugin = rootProject.libs.plugins.spotless.get().pluginId)
    configure<com.diffplug.gradle.spotless.SpotlessExtension> {
        java {
            target("src/**/*.java")
            googleJavaFormat()
            licenseHeaderFile(rootProject.file("spotless/spotless.license.kt"))
            trimTrailingWhitespace()
            endWithNewline()
        }
        kotlin {
            target("src/**/*.kt")
            ktlint("1.0.1").editorConfigOverride(mapOf("ktlint_function_naming_ignore_when_annotated_with" to "Composable"))
            licenseHeaderFile(rootProject.file("spotless/spotless.license.kt"))
            trimTrailingWhitespace()
            endWithNewline()
        }
        kotlinGradle {
            target("*.gradle.kts")
            ktlint("1.0.1")
            licenseHeaderFile(
                rootProject.file("spotless/spotless.license.kt"),
                "plugins"
            )
            trimTrailingWhitespace()
            endWithNewline()
        }
        format("xml") {
            target("src/**/*.xml")
            licenseHeaderFile(
                rootProject.file("spotless/spotless.license.xml"),
                "(<[^!?])"
            )
            trimTrailingWhitespace()
            endWithNewline()
        }
    }
}

detekt {
    config.setFrom("config/detekt/detekt.yml")
    allRules = true
    buildUponDefaultConfig = false
}
