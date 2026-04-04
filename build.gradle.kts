val studioCompilePath: String by project
val studioRunPath: String by project

plugins {
    alias(libs.plugins.intelliJPlatform)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.changelog)
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        androidStudio("2025.3.1.1")
        plugin("org.jetbrains.android:253.29346.138")
    }
    implementation(libs.kotlinx.coroutines)

    testImplementation(libs.junit)
}

intellijPlatform {
    pluginVerification {
        ides {
            recommended()
        }
    }
}
