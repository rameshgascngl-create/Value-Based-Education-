# Phase XI engineering and verification guide

Branch phase-xi-academic-enhancement starts at cc5a24f. Main remains separate. Use JDK 17 and Gradle wrapper 8.9. Version 0.3.0 has code 3 and retains the package ID, Android SDK 23 minimum, SDK 35 compile and target settings and Kotlin Compose UI.

## Runtime and storage

Read both JSON assets on Dispatchers.IO. Validate the base book, overlay revised items by ID, append new chapter questions and create in-memory lookup tables for papers, glossary entries and related chapters. No server, Internet permission, browser engine, tracking, account, ads or remote data source is required. Search uses NFC and canonical forms for selected inflections and compound spellings. It is a bounded alias list.

Chapter completion, recent chapter, language and bookmarks keep the existing SharedPreferences keys. Before the first v3 answer write, restore legacy choices for unchanged questions only. Revised IDs start unanswered so earlier choices cannot be presented as responses to new stems. Practice results are separate from the temporary exam attempt. Exam responses use Compose saved instance state during recreation, with a 5,000-character limit per written answer. Leaving the paper discards the attempt. The privacy screen clears study preferences. Backup and device-transfer exclusions remain in the manifest and extraction resource.

## Verification

Run python tools/validate_content.py, then ./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug :app:assembleDebugAndroidTest and ./gradlew connectedDebugAndroidTest. The validator checks the Phase VII hash, stable keys, option uniqueness, ID links and marking totals. The JVM suite also loads the merged assets. Compose tests cover practice-paper submission, heading and action semantics, navigation, Tamil search and 504 chapter body comparisons.

The workflow requests Android 14 on a Pixel 2 profile at 720 × 1280 and density 320. The gesture probe reads the actual override dimensions. The extra Python device check is for an isolated CI emulator only. It clears test data, requests gesture navigation, increases font scale, drives Android UI Automator, force-stops the app and checks saved state after a fresh launch. It uses an edge swipe. Check the actual workflow logs for results, sampled PSS, heap limit and loading duration. Samples are not continuous memory peaks or hardware benchmarks. No test certifies spoken TalkBack output.

## Lint decisions

No warnings are suppressed. The SDK 35 target notice needs a coordinated target-behaviour and AGP upgrade. The two Compose BOM notices describe the same version in production and test scopes. Keep them aligned during migration. Update Activity Compose with navigation and edge-to-edge regression tests. Update AndroidX test JUnit with instrumentation runner compatibility checks. Resolve newer SDK and compiler requirements in a separate build migration. A successful build does not close these maintenance items.

## Release gates

Inspect actual TalkBack output and focus order, Tamil glyphs and line breaks, predictive Back, low-memory restarts, offline launch and data deletion on physical hardware. Review bilingual keys, examples and rubrics with faculty. Do not merge before both reviews. Debug APKs from different runners may have incompatible signing keys. Use a spare device or test profile to avoid risking existing progress.
