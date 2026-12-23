import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.jetbrains.compose)
}

group = "com.yasirango.lifeos"
version = "1.0.0"

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.swing)
}

compose.desktop {
    application {
        mainClass = "com.yasirango.lifeos.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "LifeOS"
            packageVersion = "1.0.0"
            description = "LifeOS - Personal Command Center"
            vendor = "Yasir"

            windows {
                menuGroup = "LifeOS"
                shortcut = true
                perUserInstall = true
                upgradeUuid = "a4d9f1b2-7c3e-4b8a-9f1d-2e5c6b7a8d9e"
                iconFile.set(project.file("src/main/resources/icon.ico"))
            }
        }
    }
}
