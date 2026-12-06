import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure Kotlin: business rules with no Android, network or storage dependencies
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
