plugins {
    kotlin("jvm") version "2.2.20"
    id("org.jetbrains.compose") version "1.9.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.20"
}

group = "com.mjplayer"
version = "1.0.0"

repositories { google(); mavenCentral() }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.openjfx:javafx-media:21.0.7:win")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
    implementation("org.xerial:sqlite-jdbc:3.50.3.0")
    implementation("com.google.code.gson:gson:2.13.1")
    implementation("uk.co.caprica:vlcj:4.8.3")
}

kotlin { jvmToolchain(17) }

compose.desktop {
    application {
        mainClass = "com.mjplayer.desktop.MainKt"
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe)
            packageName = "MJ Player"
            packageVersion = "1.0.0"
            description = "MJ Player for Windows"
            vendor = "MJ Player"
            windows {
                menu = true
                shortcut = true
                dirChooser = true
            }
        }
    }
}
