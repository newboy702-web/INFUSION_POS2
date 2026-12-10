plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
}

compose.desktop {
    application {
        mainClass = "com.infusion.desktop.MainKt"
        nativeDistributions {
            val userJdk = file("C:/Users/User/.gradle/jdks/azul_systems__inc_-21-amd64-windows.2")
            if (userJdk.exists()) {
                javaHome = userJdk.absolutePath
            }
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi
            )
            packageName = "InfusionPOSDesktop"
            packageVersion = "1.0.0"
            description = "Infusion Cafe POS Desktop Edition"
            copyright = "© 2026 Jan Paul L. Bresenio. All rights reserved."
            vendor = "Infusion Cafe"

            windows {
                menu = true
                shortcut = true
                dirChooser = true
                perUserInstall = true
                iconFile.set(project.file("src/main/resources/icon.ico"))
            }
        }
    }
}
