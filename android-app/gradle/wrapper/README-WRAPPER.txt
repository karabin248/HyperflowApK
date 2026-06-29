gradle-wrapper.jar is intentionally absent from this zip.

It is a binary file (~63 KB) that acts as the bootstrap loader for the Gradle
wrapper. Android Studio downloads and caches it automatically when you first
open or sync the project — you do not need to add it manually.

If you want to generate it yourself without Android Studio:
  1. Install Gradle 8.9 locally
  2. Run: gradle wrapper --gradle-version 8.9
     This regenerates gradlew, gradlew.bat, gradle-wrapper.properties, AND
     gradle-wrapper.jar in one step.

Alternatively, any existing Android project's gradle/wrapper/gradle-wrapper.jar
built against Gradle 8.x is compatible and can be copied here directly.
