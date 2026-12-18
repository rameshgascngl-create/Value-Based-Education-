# Physical-device test sheet · VALUE EDUCATION 0.4.0

One copy per device and build. No physical results are prefilled. Record model, OEM skin, API/security patch, RAM, display and density, app commit and APK SHA-256, install path, navigation mode, font/display scales, Tamil keyboard and TTS engine, date and tester. For every row record pass, fail or blocked, the actual result and evidence filename. Use a dedicated test profile and synthetic responses. Preserve existing study data. A debug signature mismatch requires a fresh profile or a matching signing key.

Prioritise an Android 11 handset with both navigation modes, a low-memory API 23–28 phone, a current API 35+ handset and a tablet or foldable. Include one narrow screen and one OEM skin with customised gesture handling.

|Check|Procedure and expected outcome|
|---|---|
|□ Installation|Verify the hash before installing. Check package org.gasczoology.valueeducation and version code 4. Confirm Home opens with no permission requests. If signing keys match, repeat over a populated Phase XII installation.|
|□ Network isolation|Enable airplane mode and turn off Wi-Fi, mobile data, Ethernet and tethering. Confirm no active network. Force-stop and reopen. Open each unit, evidence, gallery, glossary, Constitution, cases and papers. All text and interactions must work.|
|□ Timing|Record five cold starts, first chapter, first search and repeat edits separately. Repeat five chapter/Home cycles before and after opening all assessments. Record visible stalls and memory pressure. Keep power, temperature, app build and network state comparable.|
|□ Search and languages|Search justice, சமூகநீதி and சமூக நீதியின் பொருளும் தேவையும். Confirm Chapter 1. Try a no-match string and clear. Switch English, தமிழ் and Both while scrolled. Check combining marks and section order.|
|□ Saved work|Bookmark and complete Chapter 1. Answer a quiz, note score and reopen after force-stop and reboot. Verify language, recent chapter, bookmark, completion and score. Remove the bookmark and repeat.|
|□ Paper|Enter Tamil and English answers and select MCQs. Rotate and background. Check exact draft text. Test Keep working and Discard with toolbar and system Back. Submit a separate attempt and verify score. Record process-death behaviour separately. Drafts are temporary.|
|□ Android 11 Back|Use both edges at three heights. Verify actual previous destination and scroll position. Repeat with button navigation and toolbar Back. Compare Settings → Display with hardware Back. Record misdirected taps and any OEM edge panels.|
|□ Scaling|At 1.3×, 1.5× and 2× in both orientations and themes, scroll Chapter 15 section 2 from first to last line. Check bilingual headings, Tamil vowel marks, language chips, keyboard, score and long answer choices. Verify access to bottom controls.|
|□ Accessibility|Use TalkBack swipe navigation, then Switch Access. Check heading order, focus return, Back, selected language, selected answer, progress, score, expanded state and discard dialog. Verify Tamil pronunciation and controllability without colour. Measure targets ≥48 dp and contrast ≥4.5:1 for normal text and ≥3:1 for large text.|
|□ Recovery and privacy|Cancel Clear study data and verify retention. On the disposable profile only, confirm clear, reopen and verify initial state. Restore network and display settings.|

Stop acceptance on crashes, incorrect scores, lost saved work, inaccessible content, unexpected network dependency or disclosure. Attach anonymised screenshots or recordings, reproducible steps and a retest result for each defect. Record any untested combinations explicitly.
