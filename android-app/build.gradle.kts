// Top-level build file. Plugin versions are declared here (apply false) and
// actually applied in app/build.gradle.kts. This keeps version resolution
// centralized for the single :app module in this project.
plugins {
    id("com.android.application") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
}
