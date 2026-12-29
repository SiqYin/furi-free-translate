import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
    testImplementation(libs.junit)
}

compose.desktop {
    application {
        mainClass = "com.siqyin.furitranslate.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "FuriFreeTranslate"
            packageVersion = "0.3.0"
            description = "Free & open-source AI translator powered by Index Translate"
            copyright = "© 2026 SiqYin"
            vendor = "SiqYin"

            // Include TLS/crypto, charsets, desktop/Robot, and networking modules required by OkHttp + Compose.
            modules(
                "java.base",
                "java.desktop",
                "java.logging",
                "java.naming",
                "java.net.http",
                "java.prefs",
                "java.management",
                "java.sql",
                "jdk.crypto.ec",
                "jdk.crypto.cryptoki",
                "jdk.charsets",
                "jdk.unsupported",
            )

            windows {
                menu = true
                menuGroup = "Furi Free Translate"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "9c3f1d7a-4b28-4e61-a8d2-5f0b7c2e19a4"
                iconFile.set(rootProject.file("assets/icon.ico"))
            }

            linux {
                packageName = "furi-free-translate"
                debMaintainer = "SiqYin <SiqYin@users.noreply.github.com>"
                menuGroup = "Utility"
                appCategory = "Utility"
                shortcut = true
                iconFile.set(rootProject.file("assets/icon.png"))
            }
        }
    }
}
