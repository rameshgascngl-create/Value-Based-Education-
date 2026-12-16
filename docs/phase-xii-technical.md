# Phase XII engineering notes

[Benchmark method and observations](phase-xii-performance.md) · [Privacy](privacy.md) · [Editorial audit](phase-xii-academic.md)

## Build and storage

Package org.gasczoology.valueeducation, version 0.4.0 (4). Kotlin and Compose remain native. JDK 17 and Python 3 are required on the build machine. Run the following from the repository root.

```sh
python3 tools/validate_content.py
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug :app:assembleDebugAndroidTest
./gradlew connectedDebugAndroidTest
```

Use an isolated gesture-enabled test emulator. The device checks deliberately clear the app’s study preferences on the disposable CI emulator. Never run them against a device with real student data.

The build generates compact UTF-8 JSON under app/build/generated/reader. It merges the base, Phase XI and Phase XII in order. Base source files remain intact in Git. The APK carries derived chapters and resources instead of three redundant copies. Tests load original assets from the separate instrumentation APK. Validation checks section IDs, base hash, preserved chapter fields, question keys, resource counts, practice-paper references and three-stage overlays.

Home requires a catalogue of unit and chapter metadata. Each full chapter is loaded on demand, once per process. Search reads a precomputed index, with Kotlin query normalization matching the build aliases. Full assessment and related-term indexes are deferred to the relevant routes. Opening all assessments can still load the entire book. The process cache deliberately keeps chapters already visited. Memory pressure signalling is a functional test, not an out-of-memory benchmark.

## Navigation and evidence

Use the exact commit’s Actions run and Android-reports artifact. Compose tests check English, Tamil and combined text for every section. The controls use semantics for headings, selection, click actions and expanded state. Physical speech, switch access and predictive Back are still open. The appearance job captures the Tamil chapter in portrait and landscape at four font scales. Review screenshots as well as XML. Mixed-language screen-reader pronunciation depends on installed voices.

The route history has at most 24 entries with per-entry saved scroll state. At the cap, navigation replaces the last entry. Queries are limited to 256 characters. Written drafts allow 5,000 UTF-16 units per question. Both Back controls go through the discard prompt when an unfinished attempt has edits. Assessment responses and chapter data are excluded from the activity bundle except the current practice paper and simple UI state. The size regression records an actual saved bundle on recreation against a 256 KiB test budget. It does not prove that every Android transaction is safe.

The earlier 320 × 640 default Android 11 image constrained the requested override to 640 × 1280. Hardware Back succeeded while injected swipes did not. The workflow tests the measured edges and compares the destination in the OS Settings application with the actual hardware Back destination. An unrelated screen opened by a misinterpreted swipe is not a successful Back action. The generic image is reported separately when neither app receives system Back. A gesture failure on the Pixel profiles or a Settings success paired with reader failure fails the job.

## Dependency decisions

The five inherited lint notices remain visible. No suppressions were added.

| Finding | Decision |
|---|---|
| Target SDK 35 | Retain for this test baseline. [AGP 8.7 compatibility](https://developer.android.com/build/releases/agp-8-7-0-release-notes) sets the supported API ceiling at 35. A later target requires a separate toolchain migration and target behaviour tests. |
| Compose BOM 2024.12.01 in app and Android tests | Two warnings describe the same version. Upgrade both configurations together and compare Tamil layout, focus, saved state and memory. |
| Activity Compose 1.9.3 | Evaluate the newer stack with navigation callbacks, edge-to-edge and API 23 support as a separate change. |
| AndroidX test JUnit 1.2.1 | Test runner compatibility and emulator matrix before a test-only update. |

No package upgrade was necessary for this debug build. This decision does not establish store compliance. CI also reports older JavaScript action targets. Keep workflow upgrades separate from timing comparisons.

## Review gates

The public repository hosts the policy document. The app does not use network permission. Local deletion clears study preferences and resets UI values. The test checks the preference store. Cloud backup and transfer are excluded by Android configuration. An actual restore onto a second device has not been attempted. Inspect physical devices, complete bilingual faculty review and resolve outstanding concerns before considering any merge.
