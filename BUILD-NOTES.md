# PreViz build notes

Open the project in Android Studio (or run `gradle build`). The build files were generated from the
project model, so expect to adjust them on the first sync.

## Versions

- Android Gradle plugin 8.13.0
- Kotlin 2.4.0
- Gradle 8.13 (the wrapper properties are here; the `gradlew` scripts are not,
  so run `gradle wrapper` once or let Android Studio do it)

Kotlin is newer than the D8/R8 this AGP bundles, which warns about Kotlin metadata it cannot rewrite.
Raising the AGP version clears that.

## Modules

- `:app` (app): Android app

## Notes

The Android SDK location is not stored: Android Studio writes `local.properties` on the first sync,
or set `sdk.dir` there yourself.
