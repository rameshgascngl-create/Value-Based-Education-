# VALUE EDUCATION · Phase XIII verification · 18 December 2026

**Review build 0.4.0 (4)** on phase-xiii-validation. Faculty moderation and physical testing remain open. No production signing, release, publication or merge. The tested app revision is 22f52fecf28d5e69c27e2d10e54fef96a1457733. Subsequent evidence and checklist files are outside app inputs.

**Final CI outcome** — [All six jobs passed](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50221888941) with the stock Android 6 configuration. In the first matrix attempt the API 34 guard observed network 101 and stopped before testing. The [rerun](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50221888941/job/154893558786) recorded no default network before and after testing, 10 connected tests, 90 reading modes in 36,043 ms, sampled PSS up to 131,196 KiB, restored data after a process restart and captures in both orientations. No check was bypassed. The following report distinguishes the original artifact run from follow-up matrix results.

## Provenance and files

* Verified phase-xii-release-hardening at c3f085f9674ebe5b80045e98c7856d3532e4994b, preserving tested d819008ec82180dad8eb43579d4ce6a9cae856ab. Tracked files were clean. Left the untracked nested project untouched.
* [First run](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50218485592) at 7c4287f66681896e112080bbf33b449217d2be62 passed six jobs. Added offline checks, timed navigation, API 23/35 journeys, a wrapping toolbar, test runner update, 60 revised explanations and Chapter 15 Tamil corrections.
* [Final application run](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006) at 22f52fe adds 30 scenario explanations, distractor changes, assessment target sizing and migration checks. [Debug artifact](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/artifacts/17192213113) and [unsigned build with dependency report](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/artifacts/17192463794) are time-limited Actions downloads. Extract before hashing.

|APK|Bytes|SHA-256 of APK|
|---|---:|---|
|app-debug.apk|10575700|2e7755a0aa5f23ea841814c19ec5ae87525612b5b3a8ee1242ff01510337d4dd|
|app-release-unsigned.apk|7219257|59dfd25dcb9dcd1ef0d8f370269de8b7c9af08e87fd5d91c073dfddc2b6dd13f|

Local apksigner verified debug v1 and v2 signatures. The v1 check warns about META-INF metadata outside JAR protection. AAPT confirmed org.gasczoology.valueeducation, SDK 23 minimum and target 35, only the package-specific receiver permission. No Internet permission. Use a test profile. Independently generated debug keys can prevent an in-place update. Do not uninstall a populated student copy to bypass that check. CI matrix jobs rebuild from the same source and can produce different APK hashes.

## Academic and persistence checks

[Chapter findings](phase-xiii-academic.md) · [300-item moderation inventory](phase-xiii-moderation.csv) · [Faculty form](phase-xiii-faculty.md) · [Device form](phase-xiii-device.md)

The base textbook hash is unchanged. Compared 34 files in each APK with fresh packer output, all byte-identical. Content checks covered 5 units, 30 chapters, 168 sections, 3,768 bilingual fields including catalogue labels, 300 MCQs, 200 glossary entries, 150 links, 60 cases, 30 labs, 90 written answers, 5 papers, 15 profile links and 20 provisions. Retained IDs and answer positions. The Chapter 15 change restores denominator guidance and the warning against assuming group characteristics. Review included structural checks across the corpus and selected close readings. No claim of perfect translation or validated distractor performance.

The v3 migration compares stems, options and keys before invalidating an attempt. Of 93 overlay items, 63 change one of those fields relative to XI and 30 change only the rationale. Existing v4 choices keep their positions. A retained answer to a reworded distractor is historical evidence only. Use fresh attempts in classroom pilots.

## Lint disposition

|Original location|Finding and decision|
|---|---|
|app/build.gradle.kts 24|OldTargetApi. Keep 35, the [AGP 8.7 supported ceiling](https://developer.android.com/build/releases/agp-8-7-0-release-notes). A target increase needs separate behaviour and toolchain testing.|
|36|Compose BOM 2024.12.01. Lint proposes 2026.12.00. Retained the runtime baseline for layout, focus and performance comparisons.|
|37|Activity Compose 1.9.3. Lint proposes 1.13.0. Keep current Back and inset behaviour while testing the Android 11 issue. Review [Activity changes](https://developer.android.com/jetpack/androidx/releases/activity) during migration.|
|44|Android test BOM. Keep aligned with line 36 to avoid differing Compose test and app versions.|
|46|Updated test-only JUnit extension 1.2.1 to [1.3.0](https://developer.android.com/jetpack/androidx/releases/test). Removed this warning without altering the resolved release dependency graph.|

No lint suppressions. Version notices and target readiness remain separate from security assurance. CI action deprecations still need maintenance.

## Performance protocol

The [startup artifact](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/artifacts/17192922941) compares instrumented XI f6b2269 with XIII on one API 34 Pixel 2 emulator, five force-stop and five same-process task recreations per build. Median Home times were 10,974 → 2,440 ms cold and 5,759 → 735 ms warm. The earlier XII measurements were on another host run. No XII-to-XIII regression or improvement can be inferred from these samples.

SmokeTest.offlineJourney measures Compose test operations through idle, including scrolling, input, result assertion and test synchronization. First search opening and first query are separate. Replacement queries are சமூகநீதி, social justice and justice. A cycle enters Unit I and Chapter 1 and returns twice. PSS is process-wide proportional memory sampled after idle, including instrumentation. These are single-session observations, unsuitable for tail latency or leak diagnosis. API 34 runs alongside other tests and may have populated caches. Standalone compatibility jobs provide the cleanest first-use evidence.

|API|Open search ms|First query ms|Three replacements ms|Chapter ms|Assessment ms / PSS KiB|Five cycles ms|
|---|---:|---:|---|---:|---|---|
|34|178|325|70, 81, 90|127|394 / 108948|709, 394, 330, 315, 312|
|35|465|1010|336, 261, 376|1247|626 / 107379|801, 671, 706, 680, 612|

After five cycles PSS was 110,501 KiB on API 34 and 112,910 KiB on API 35. Intermediate samples rose to 118,602 and 124,287 KiB respectively. The separate 90-mode reading sweep took 38,846 ms with maximum sampled PSS 130,552 KiB. Process PSS includes native and shared pages. It cannot be directly compared with the Java heap ceiling.

## Offline and compatibility evidence

* API 34 Pixel 2. Disabled cellular data and Wi-Fi. Connectivity reported no active default network before the suite and after the process-restart probe. The [test reports](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/artifacts/17193216727) show **10/10 connected debug tests** in 94.102 seconds, no skips. Rechecked the quiz score after activity recreation, restored a 4,500-unit Tamil draft and measured a 12,708-byte saved-state bundle. Keep working and Discard paths passed. Force-stop changed PID from 5243 to 5489 and restored completion, bookmark, language and recent chapter. Quiz and draft checks cover recreation, not force-stop or reboot. Unsaved exam drafts remain temporary.
* API 30 Pixel 2 and generic images. Both passed completion and bookmark restoration. Pixel edge Back passed. The generic image reproduced missed edge input in both Settings and the reader with hardware Back working. The job explicitly warns. Test this on an Android 11 handset.
* API 35 x86-64. Confirmed no active default network and passed the standalone search, chapter, assessment and navigation journey. No claim of a full suite at this SDK.
* Debug and release JVM suites each passed 7/7 with zero skips. Lint reported zero errors and four retained warnings. Debug, unsigned release and debug test APK assembly passed. Only the debug variant ran on emulators.

## Accessibility

The app now allows the heading to wrap, honours top and horizontal safe insets and keeps minimum sizes on Back, language chips and quiz cards. Inspected [light portrait](phase-xiii-evidence/appearance/body-0.png) and [dark landscape](phase-xiii-evidence/appearance/body-1.png) at 2×. The Tamil toolbar title fits and a scrolled paragraph is visible in both. The leading line can be partly outside the viewport mid-scroll. The additional swipe in the capture script improved evidence of reachability.

At 1.0×, 1.3×, 1.5× and 2.0× the three language controls each measured at least 48 × 48 dp in both orientations. Sampled body foreground/background contrast was 16.23:1 light and 14.35:1 dark. These measurements cover those controls and palettes only. Run python tools/inspect_appearance.py docs/phase-xiii-evidence/appearance with Pillow. The trees and Compose assertions check labels, clickable actions, heading semantics and 504 body/mode comparisons. They cannot verify spoken pronunciation or focus order on a real device. Light landscape, dark portrait, full keyboard coverage and larger device matrices remain open.

## Android 6 investigation

The first Phase XIII revision passed the standalone instrumentation journey on API 23 x86. Results for the final application differ. In [attempt one](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/job/154882142969) instrumentation aborted after installation and offline confirmation. [Attempt two](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/job/154885459863) raised “Snapshot is not open” in MutableSnapshot.apply during recomposition under TestMonotonicFrameClock. [Attempt three](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50219138006/job/154886924367) returned “System has crashed”. The overall 22f52fe run therefore failed despite the successful build and API 34 suite.

The additional [packaged APK control](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50221086779) at 90776c75d861031418e5d2d7dcbcc7c24e887dfd installed the exact SHA-256-checked debug artifact on both API 23 Google APIs architectures without the test APK. The 64-bit image displayed Home. Both profiles then failed to return valid accessibility XML. Android shell logs showed ClassNotFoundException and SIGABRT in com.android.commands.uiautomator.Launcher, with com.android.commands.input.Input also failing on x86_64. These failures establish instability beyond the reader but do not settle the cause of the Compose error. The [repeat build](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50221086671) also reported an abort in the API 23 instrumentation command. These follow-up commits changed verification infrastructure only.

At 0279bf5d297c4a9c1c1a1b6543e49451615d819d the [stock API 23 control](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50221458823) passed on **both x86 and x86_64**. Both verified the reviewer APK hash, installed it, disabled mobile data and Wi-Fi, confirmed no default network and exercised Home, English search, reading, bookmarking, completion, Tamil switching, force-stop, restored completion and bookmark, Back and entry to item 1 of 300. This test used the system accessibility tree with a single virtual core and 2048 MiB RAM. It did not submit the entire assessment. The control changed image, CPU allocation and dump error handling together, so it cannot identify a single root cause. No application workaround or minimum SDK change was made.

[Final matrix](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50221888941) at 6712a229b7be5d2893cec0334aeeacce370b07f7 uses stock API 23 with one core for the instrumentation run and requires offline confirmation for both boundary SDKs. Git comparison with 22f52fe shows no changes under app or to the asset packer.

Both standalone journeys passed with no active default network. [Raw operations and PSS by job](phase-xiii-evidence/journeys.csv) include the earlier comparison. Timings vary between emulator hosts.

|Final API|Open search ms|First query ms|Replacement queries ms|Chapter ms|Assessment ms / PSS KiB|Five round trips ms|Final PSS KiB|
|---|---:|---:|---|---:|---|---|---:|
|23|213|238|43, 57, 34|93|275 / 52687|420, 251, 230, 212, 210|56150|
|35|377|778|259, 299, 226|329|897 / 125984|490, 364, 374, 320, 363|113798|

The API 23 samples increased across the five cycles. Perform a longer low-memory soak with heap analysis before drawing a conclusion. Neither stock-image success nor the separate packaged checks erase the Google APIs image failures. Retain API 23 in the physical test plan.

## Handover

Re-run python tools/validate_content.py and python tools/review_pack.py at the repository root. Regenerate the moderation inventory with python tools/review_questions.py and the three CSV worksheets with python tools/faculty_packet.py. Reviewers should work on separate copies. The two blind sheets contain no key. Use the discussion sheet only after independent scoring. The [saved connected-test XML](phase-xiii-evidence/smoke.xml), [startup samples](phase-xiii-evidence/timings.json) and [screen captures and trees](phase-xiii-evidence/appearance) correspond to 22f52fe. Keep the hash-identified APK as the common device baseline.

Faculty decisions, TalkBack and switch operation, offline reboot, OEM gesture behaviour, the Android 6 image discrepancy and longer memory observations remain open. No automated pass substitutes for those decisions.
