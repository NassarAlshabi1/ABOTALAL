import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // Version is declared once in the root build file (apply false). Requesting it
    // again here fails because the Kotlin plugin is already on the build classpath
    // via the Compose plugin with an unknown version.
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    testImplementation(libs.junit)
}
