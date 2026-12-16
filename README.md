# VALUE EDUCATION · விழுமியக் கல்வி

Native Android undergraduate value education learning application (development draft). Kotlin 2.0.21, Jetpack Compose Material 3, AGP 8.7.3, Gradle 8.9, JDK 17, compile/target SDK 35, min SDK 23. No WebView, runtime server, internet permission, analytics or ads.

## Content and scope
The bundled `app/src/main/assets/content.json` is the unmodified Phase VII dataset (5 units, 30 chapters, 175 MCQs, 60 cases, 30 decision exercises, 153 glossary entries, 20 constitutional cards, 15 reformer profiles and 4 evidence exercises). English, Tamil and bilingual reading, chapter search, quiz explanations, bookmarks, local progress, exams, revision paths and classroom guide are implemented in development source. References display as text. The content remains an academic draft; independent Tamil, legal and historical review is outstanding. No release signing configuration is included.

## Build

Use JDK 17, Android SDK 35 and the included Gradle 8.9 wrapper.

```sh
python3 tools/validate_content.py
./gradlew assembleDebug lintDebug testDebugUnitTest assembleDebugAndroidTest
./gradlew connectedDebugAndroidTest
```

The final command requires a fresh test device or emulator. Tests change study preferences.
GitHub Actions uploads the APK from `app/build/outputs/apk/debug/app-debug.apk` as
`ValueEducation-debug` and runs instrumentation on API 30. Check the run and
Android-reports artifact for test results.

## Publishing
Target repository: https://github.com/rameshgascngl-create/Value-Based-Education-
Package ID: `org.gasczoology.valueeducation` (proposed; verify before first distribution). Version 0.1.0, versionCode 1. Add release signing, store icon matching, public privacy-policy URL and verified developer grievance details before store submission. Keep keystore and secrets outside source control. Do not overwrite the content dataset or renumber chapter IDs when making editorial changes.

