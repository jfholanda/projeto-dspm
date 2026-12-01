@file:Suppress("DEPRECATION", "DEPRECATION_ERROR")

import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

val localSupabaseProperties =
    Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }
val supabaseProjectUrl = localSupabaseProperties.getProperty("supabase.url", "")
val supabasePublicKey = localSupabaseProperties.getProperty("supabase.anonKey", "")
val generatedSupabaseConfig = layout.buildDirectory.dir("generated/supabase/commonMain")
val generateSupabaseConfig =
    tasks.register("generateSupabaseConfig") {
        inputs.property("supabaseProjectUrl", supabaseProjectUrl)
        inputs.property("supabasePublicKey", supabasePublicKey)
        outputs.dir(generatedSupabaseConfig)
        doLast {
            fun String.asKotlinAssignment(): String {
                val chunks =
                    chunked(72)
                        .ifEmpty { listOf("") }
                        .map { chunk ->
                            "\"" + chunk.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""
                        }
                return if (chunks.size == 1) {
                    " = ${chunks.single()}"
                } else {
                    " =\n                        " + chunks.joinToString(" +\n                            ")
                }
            }
            val source =
                """
                package br.ufrn.revysa.data.remote

                internal object GeneratedSupabaseConfig {
                    const val PROJECT_URL${supabaseProjectUrl.asKotlinAssignment()}
                    const val PUBLIC_KEY${supabasePublicKey.asKotlinAssignment()}
                }
                """.trimIndent()
            val destination = generatedSupabaseConfig.get().file("br/ufrn/revysa/data/remote/GeneratedSupabaseConfig.kt").asFile
            destination.parentFile.mkdirs()
            destination.writeText("$source\n")
        }
    }

plugins {
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    jvm("desktop")

    sourceSets {
        val desktopMain by getting
        val commonMain by getting

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.navigation.compose)
            implementation(libs.material3.adaptive)
            implementation(libs.compose.preview)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.datastore.preferences.core)
            implementation(libs.markdown.renderer)
        }

        commonMain.kotlin.srcDir(generatedSupabaseConfig)

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
            implementation(libs.ktor.client.mock)
        }

        val desktopTest by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation("org.jetbrains.compose.ui:ui-test-junit4:1.12.0")
            }
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.ktor.client.cio)
        }
    }
}

tasks.configureEach {
    if (name.startsWith("compile") && name.contains("Kotlin", ignoreCase = true)) dependsOn(generateSupabaseConfig)
    if (name.contains("ktlint", ignoreCase = true) || name == "detekt") dependsOn(generateSupabaseConfig)
}

android {
    namespace = "br.ufrn.revysa"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "br.ufrn.revysa"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

compose.desktop {
    application {
        mainClass = "br.ufrn.revysa.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "br.ufrn.revysa"
            packageVersion = "0.1.0"
        }
    }
}

detekt {
    buildUponDefaultConfig = true
    parallel = true
    source.setFrom(fileTree("src") { include("**/*.kt") })
    config.setFrom(rootProject.file("config/detekt.yml"))
}

dependencies {
    debugImplementation(libs.compose.tooling)
}
