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
        jvmArgs += listOf(
            "-Xms64m",
            "-Xmx256m",
            "-Dskiko.renderApi=DIRECT3D",
            "-Dskiko.windows.touch.enabled=true"
        )
        nativeDistributions {
            val userHome = System.getProperty("user.home")
            val gradleJdks = file("$userHome/.gradle/jdks")
            val validJdk = gradleJdks.listFiles()?.firstOrNull { jdkDir ->
                file("${jdkDir.absolutePath}/bin/jpackage.exe").exists() || file("${jdkDir.absolutePath}/bin/jpackage").exists()
            }
            if (validJdk != null) {
                javaHome = validJdk.absolutePath
            }

            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi
            )
            packageName = "InfusionPOSDesktop"
            packageVersion = "1.0.0"
            description = "Infusion Cafe POS Desktop Edition for Windows 10 & 11"
            copyright = "© 2026 Infusion Cafe. All rights reserved."
            vendor = "Infusion Cafe"

            windows {
                menu = true
                shortcut = true
                dirChooser = true
                perUserInstall = false
                upgradeUuid = "a1895c9c-3e4c-4ca5-a57d-f340bd3ee0b4"
                iconFile.set(project.file("src/main/resources/icon.ico"))
            }
        }
    }
}
