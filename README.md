# VALUE EDUCATION · விழுமியக் கல்வி

Native Android undergraduate value education learning application (development draft). Kotlin 2.0.21, Jetpack Compose Material 3, AGP 8.7.3, Gradle 8.9, JDK 17, compile/target SDK 35, min SDK 23. No WebView, runtime server, internet permission, analytics or ads.

## Phase XII · 0.4.0 (4)

[Public privacy policy / தனியுரிமைக் கொள்கை](docs/privacy.md) · [Academic review](docs/phase-xii-academic.md) · [Technical notes](docs/phase-xii-technical.md)

Install Python 3 in addition to the Android tools below. The preBuild task runs tools/pack.py to generate a catalogue, a search index, resources and 30 chapter files under app/build/generated/reader. Edit the source JSON overlays, never the generated output. The unchanged base and Phase XI assets are test fixtures. Production readers use the packed data. There is no Python dependency on the device.

## Phase XI · 0.3.0

[Academic review](docs/phase-xi-academic.md) · [Correction ledger](docs/phase-xi-corrections.csv) · [Technical notes](docs/phase-xi-technical.md)

Open **Practice and examinations** on the home screen for five unofficial practice papers and chapter feedback. Within a chapter use **Flashcards** and **Revision and misconceptions** for recall and the interactive study path. The offline phase11.json overlay expands the original data to 300 questions and 200 terms. Keep this branch separate until physical testing and faculty review.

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
Package ID: `org.gasczoology.valueeducation` (proposed; verify before first distribution). Version 0.4.0, versionCode 4. Add release signing, store icon matching, public privacy-policy URL and verified developer grievance details before store submission. Keep keystore and secrets outside source control. Do not overwrite the content dataset or renumber chapter IDs when making editorial changes.

