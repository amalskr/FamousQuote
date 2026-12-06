import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure Kotlin: business rules with no Android, network or storage dependencies
plugins {
    alias(libs.plugins.kotlin.jvm)
    // In-memory repository doubles shared with the :app tests
    `java-test-fixtures`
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

dependencies {
    // api: Flow, SharedFlow and CoroutineScope are part of the domain's public types
    api(libs.kotlinx.coroutines.core)

    // Unit tests
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
