# VALUE EDUCATION · விழுமியக் கல்வி

Native Android undergraduate value education learning application (development draft). Kotlin 2.0.21, Jetpack Compose Material 3, AGP 8.7.3, Gradle 8.9, JDK 17, compile/target SDK 35, min SDK 23. No WebView, runtime server, internet permission, analytics or ads.

## Content and scope
The bundled `app/src/main/assets/content.json` is the unmodified Phase VII dataset (5 units, 30 chapters, 175 MCQs, 60 cases, 30 decision exercises, 153 glossary entries, 20 constitutional cards, 15 reformer profiles and 4 evidence exercises). English, Tamil and bilingual reading, chapter search, quiz explanations, bookmarks, local progress, exams, revision paths and classroom guide are implemented in development source. References display as text. The content remains an academic draft; independent Tamil, legal and historical review is outstanding. No release signing configuration is included.

## Build
Install Android SDK platform 35/build tools 35.0.0, JDK 17 and Gradle 8.9 (or use Android Studio with these versions). This source distribution does not contain a Gradle wrapper JAR. From the project root:

```sh
python3 tools/validate_content.py
gradle wrapper --gradle-version 8.9
gradle :app:assembleDebug :app:lintDebug :app:assembleDebugAndroidTest
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`. Use `gradle :app:connectedDebugAndroidTest` with an emulator/device to run the smoke test. GitHub Actions workflow provisions the SDK and Gradle, validates content, compiles/lints and uploads the debug APK on success; it does not run connected tests. Do not interpret a green build as a completed device or academic audit.

## Publishing
Target repository: https://github.com/rameshgascngl-create/Value-Based-Education-
Package ID: `org.gasczoology.valueeducation` (proposed; verify before first distribution). Version 0.1.0, versionCode 1. Add release signing, store icon matching, public privacy-policy URL and verified developer grievance details before store submission. Keep keystore and secrets outside source control. Do not overwrite the content dataset or renumber chapter IDs when making editorial changes.

## Validation status
Content validator passes locally. Android compilation, lint and device instrumentation have not been run in the authoring environment, which lacks Gradle and the Android SDK. This is a source project, not a verified APK.
