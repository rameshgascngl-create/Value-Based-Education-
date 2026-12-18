# VALUE EDUCATION · Phase XII review · 18 December 2026

**0.4.0 (4) remains a review build.** Faculty acceptance and physical-device testing are outstanding. No production signature, release, tag or merge. The tested application is d819008 on phase-xii-release-hardening ([Actions 50216612948](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50216612948)). The subsequent audit script and report do not change APK inputs.

## Provenance

Fetched rameshgascngl-create/Value-Based-Education-. Local and origin branches agreed at main 4c81e6f, Phase X cc5a24f, XI f6b2269 and XII ca0ef56. Tracked files were clean. An untracked nested ValueEducation_Android_PhaseVIII directory was excluded throughout. Reviewed the XI academic and technical reports and XII ledger, benchmark and engineering notes. XII already contained the catalogue and deferred loading (5c0ebab), restoration and academic changes (d76ed07, 669c558) and navigation controls (ca0ef56). Run 49790860934 passed after three failed runs. d819008 reuses one normalized query across 30 chapters or 200 terms, caches filtered results across recompositions, adds a mixed-script regression, clarifies four glossary entries and expands CI. Search latency was not instrumented.

## Academic coverage

Compared against the [MSU affiliated college Part IV syllabus, 2021–22 intake](https://www.msuniv.ac.in/images/academic/centre%20academic%20affairs/revised%20syllabus/Semesters%20I%20to%20VI%20UG%20Syllabus-%20I%20to%20IV%20PG%20Syllabus%20-%20%282021-2022%20Batch%29%20-%20Affiliated%20Colleges/UG%20-%20Part%20IV/Value%20Based%20Education.pdf). Faculty should confirm the applicable intake. All five topic clusters appear. Hours, difficulty and formal equivalence remain unverified.

|Unit and chapters|Sections / MCQs|Longest sentence EN / TA in words¹|Teaching and assessment findings|
|---|---:|---:|---|
|I · 1–6|45 / 60|31 / 23|Justice, indicators, caste, gender and reform. Scholarship rates 80% and 75% differ by five points. Compare access to the applicant pool before inferring discrimination. All 15 gallery links resolve to chapter 6. Verify dates and contested historical accounts with faculty.|
|II · 7–13|36 / 69|48 / 29|Rights, violence, protection and inclusion. Prioritise dense legal sentences for oral reading. Chapter 9 distinguishes enforceability from policy guidance. Chapter 11 separates safeguarding and reporting from investigation.|
|III · 14–19|32 / 60|30 / 27|Dependence, poverty, work, harmony and secularism. Chapter 17 correctly uses 1,200 as the unemployment denominator and 2,000 for participation. Chapter 19 asks students to identify institutional status before applying Article 28.|
|IV · 20–25|30 / 60|35 / 26|Media power, youth, consumption and globalisation. Video provenance and the sleep survey test verification and reverse causality. Check transfer with unfamiliar examples.|
|V · 26–30|25 / 51|35 / 27|Personal, family, civic, cultural and professional duties. The lab-record problem distinguishes verification from selective replacement. Option B is keyed 19 times versus D eight times. Pilot for response bias.|

¹ Whitespace tokens after splitting chapter bodies at sentence punctuation. Decimal points and abbreviations affect the estimate. This is a review aid only.

Ran python tools/validate_content.py and python tools/review_pack.py. The original SHA-256 remains c2a9c6ef8fc130e8483096295e42dc6bce11ec49b8204f7bbd0fc69c27d3aa12. Packed review traversed 3,768 English/Tamil pairs including catalogue labels. Numeric flags include written ordinals, three o’clock, 2.6 million versus 26 lakh, thousands separators, repeated denominators and Tamil words for numbers. Script flags were numeric options and NFHS labels. Chapter 15 Tamil compresses the caution on denominators and occupational stereotypes. Include this nuance in faculty review.

Validated 60 distinct case scenarios per language, 30 decision labs with distinct choices and feedback and 10 preferred answers per position, 90 written prompts and models, 300 MCQs, 200 terms, 150 links and 20 distinct constitutional provisions. All five unofficial 25-mark papers cover all units in their objective questions. Written coverage varies. See [previous changes](phase-xii-ledger.csv) and [screening](phase-xii-screening.csv) for inherited edits. The earlier inventory predates these glossary revisions.

* ve-g003 and ve-g066 now distinguish targeted support from actual access and participation in both languages.
* ve-g026 and ve-g073 distinguish choosing voluntarily after advice from acting collectively to change a timetable. Original source definitions remain in Git. No question ID or key changed in this pass.
* Retain recall items alongside applied exercises. Repeated glossary cues, plausible competing ethical responses and distractor quality still require bilingual pilots. Automated coverage and selected close readings cannot certify every translation, fact or best answer.

Cross-checked the four evidence labs against [time use](https://www.mospi.gov.in/sites/default/files/publication_reports/TUS_Factsheet_25022025.pdf), [child marriage cohorts](https://www.pib.gov.in/PressNoteDetails.aspx?ModuleId=3&NoteId=160731&lang=1&reg=3), [poverty headcounts](https://www.niti.gov.in/sites/default/files/2023-08/India-National-Multidimentional-Poverty-Index-2023.pdf#page=65) and [labour participation](https://www.pib.gov.in/PressReleaseIframePage.aspx?PRID=2057970&lang=2&reg=3). Reviewed [WHO’s historical estimate](https://www.who.int/news-room/fact-sheets/detail/alcohol), [constitutional text](https://www.legislative.gov.in/static/uploads/2025/08/b9a933fb88c0a5afba254256bc55a3f0.pdf) and [POCSO reporting provisions](https://sclsc.gov.in/theme/front/pdf/ACTS%20FINAL/PROTECTION-OF-CHILDREN-FROM-SEXUAL-OFFENCE-ACT-2012.pdf#page=10). The old India Code PDF redirected during review.

## Launch experiment

[Raw timings](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50216612948/artifacts/17192161528). Same API 34 Pixel 2 x86-64 emulator, 720 × 1280 at 320 dpi, animations disabled, requested 1536 MiB RAM and 192 MiB heap. Fresh debug installs, instrumented XI first. Five force-stop launches interleaved with task recreation retaining the PID. Boot clock before Activity Manager to second Home frame callback, milliseconds.

|Revision|Mode|Observations|Median|
|---|---|---|---:|
|f6b2269|Cold|12675, 6917, 10935, 5734, 5864|6917|
|d819008|Cold|1533, 1531, 1334, 1584, 1224|1531|
|f6b2269|Warm|7168, 3334, 3594, 2835, 3606|3594|
|d819008|Warm|338, 402, 361, 343, 355|355|

Median reductions of 77.9% cold and 90.1% warm reflect the entire Phase XII change. Eager indexing alone consumed 8.26 s of the first XI launch. Build-time search indexing, a small Home catalogue, deferred chapter and assessment work and process caching shift work off startup. Measure first search, full assessment memory and time to a successful tap on hardware. Fixed order, host load and small samples limit inference. The historical asset-only outlier used a different endpoint.

## Packaging and privacy

Compared all 34 freshly packed assets byte for byte in both downloaded APKs. Both matched. AAPT showed only the package-specific dynamic receiver permission. No Internet or dangerous permission appeared. Offline data is bundled. No airplane-mode test was recorded. Study preferences use app-private storage. Backup is disabled and preference transfer excluded. Timing logs include durations. Verify device transfer and deletion on hardware.

Dependabot alerts were disabled (403). Queried GitHub reviewed Maven advisories for 81 unique coordinates parsed from releaseRuntimeClasspath including constraints, with resolved versions where specified. Zero matches returned. A separate vulnerable Log4j control returned eight results. This screen excludes build tools, CI actions and undisclosed issues. Keep the pinned wrapper checksum and review dependency upgrades separately. SDK range starts at 23, compile and target 35. API 23 and 35+ behaviour remains untested here.

|Artifact|Bytes|SHA-256|
|---|---:|---|
|[Debug](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50216612948/artifacts/17192196004)|10563463|caa9d56d939fc750847f1bd7c29d18f426622a75841f9980a485a21f7e318387|
|[Unsigned release](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/50216612948/artifacts/17191058443)|7213477|130dd2cb12941ef9dc6ed809f1f6db1d8839fef161c47f7e497f9a931b1cb37f|

Actions artifacts expire. The unsigned APK cannot be installed directly. No signing credentials were used for release.

## Navigation

Reproduced on Android 11 generic x86-64. With gesture mode 2 and effective width 640, swipes starting at x=638, 0, 631 and 8 all missed Back. Hardware Back reached Home. In the Settings control, both edges opened Wallpaper instead of returning to the reader as hardware Back did. The API 30 Pixel 2 Google APIs image returned Home from x=718 on width 720. The generic job passes with a specific warning. This is evidence of a profile-wide input issue. No reader-specific failure was isolated, so no custom swipe handler was added. Test both edges, hardware and toolbar Back, scrolling and unsaved paper prompts on a physical Android 11 device.

## Execution

Local Gradle 8.9 distribution download timed out and local adb could not initialise its Android directory. Used disposable GitHub Actions emulators. CI also warned about Node 20 action targets and setup-java v4 deprecation. Plan a separate workflow migration.

All four jobs passed at d819008. The Gradle reports show 7/7 debug and 7/7 release JVM tests (same suite twice), 9/9 API 34 connected debug tests in 133.934 s with no skips, and lint with zero errors and five warnings (target SDK, Compose BOM twice, Activity Compose, AndroidX test JUnit). Debug, instrumentation and unsigned release assemblies succeeded. CI verified the debug signature. Release runtime was not exercised.

Coverage includes English/Tamil/both chapter semantics, Tamil search, progress, quizzes and explanations, cases, decisions, paper submission and draft handling, Back routes, recreation and local deletion. Device probes exercised bookmarks, completion after process restart and memory-pressure signalling. Accessibility trees and screenshots covered light portrait and dark landscape at 1.0, 1.3, 1.5 and 2.0 font scales. Visual review of the 2.0 captures showed readable Tamil body text in portrait and an ellipsized toolbar title. Dark landscape showed Tamil controls and section heading but the paragraph was below the visible area despite its presence in the tree. Check scrolling, contrast, edge insets, TalkBack pronunciation and switch navigation on hardware. Do not treat semantics as proof of visual coverage.

Hold RC designation pending these accessibility and physical-device checks, physical offline and gesture verification, and faculty review of both languages. Keep main unchanged.

