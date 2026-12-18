package org.gasczoology.valueeducation

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.*
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SmokeTest {
    private fun loaded() {
        compose.waitForIdle()
        compose.waitUntil(30000) {
            compose.onAllNodesWithTag("loading").fetchSemanticsNodes().isEmpty()
        }
        compose.waitForIdle()
    }
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun offlineJourney() {
        englishHome()
        fun sample(name: String, action: () -> Unit) {
            val start = android.os.SystemClock.elapsedRealtime()
            action()
            loaded()
            val elapsed = android.os.SystemClock.elapsedRealtime() - start
            android.util.Log.i("ReadingAudit", "$name ms=$elapsed pssKiB=${android.os.Debug.getPss()}")
        }
        sample("firstSearchOpen") { open(1, "Search all chapters") }
        for ((index, query) in listOf("justice", "சமூகநீதி", "social justice", "justice").withIndex()) {
            sample("query$index") {
                compose.onNode(hasSetTextAction()).performTextReplacement(query)
                compose.onNodeWithText("Meaning and Need for Social Justice").assertExists()
            }
        }
        sample("firstChapter") {
            compose.onNodeWithText("Meaning and Need for Social Justice").performScrollTo().performClick()
        }
        compose.onAllNodesWithText("1. Meaning and Need for Social Justice")[0].assertExists()
        pop()
        pop()
        sample("assessment") { open(7, "All assessment questions") }
        pop()
        repeat(5) { i ->
            sample("roundTrip$i") {
                open(2, "1. Social Justice")
                open(1, "1. Meaning and Need for Social Justice")
                pop()
                pop()
            }
        }
    }

    @Test fun launchAndOpenSearch() {
        compose.waitUntil(20000) {
            compose.onAllNodesWithText("VALUE EDUCATION").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("English", ignoreCase = false)
            .assertWidthIsAtLeast(androidx.compose.ui.unit.Dp(48f))
            .assertHeightIsAtLeast(androidx.compose.ui.unit.Dp(48f))
            .performClick()
        loaded()
        compose.onNodeWithText("Search all chapters").performClick()
        loaded()
        compose.onNodeWithText("Search English or Tamil").assertIsDisplayed()
    }

    @Test fun tamilSearchAndProgressSurviveNavigation() {
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("VALUE EDUCATION").fetchSemanticsNodes().isNotEmpty()
        }
        fun click(label: String) {
            compose.onNodeWithText(label).performScrollTo().performClick()
        loaded()
        }
        fun back() = compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        val title = "சமூக நீதியின் பொருளும் தேவையும்"
        compose.onNodeWithText("English").performClick()
        loaded()
        click("Search all chapters")
        compose.onNode(hasSetTextAction()).performTextInput(java.text.Normalizer.normalize(title, java.text.Normalizer.Form.NFD))
        click("Meaning and Need for Social Justice")
        compose.onNodeWithText("தமிழ்").performClick()
        loaded()
        compose.onNodeWithText("1. $title").assertExists()
        compose.onNodeWithText("Both").performClick()
        loaded()
        compose.onNodeWithText("1. Meaning and Need for Social Justice\n\n$title").assertExists()
        compose.onNodeWithText("English").performClick()
        loaded()
        click("Bookmark")
        click("Mark read")
        compose.activityRule.scenario.recreate()
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("Saved").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Completed ✓").assertExists()
        back()
        compose.onNodeWithText("Meaning and Need for Social Justice").assertExists()
        back()
        compose.onNodeWithText("Completed chapters: 1/30").assertExists()
        click("Bookmarks")
        click("Meaning and Need for Social Justice")
        click("Saved")
        click("Completed ✓")
    }

    @Test fun chapterActivitiesAndPrivacy() {
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("VALUE EDUCATION").fetchSemanticsNodes().isNotEmpty()
        }
        fun at(index: Int) {
            compose.onNode(hasScrollToIndexAction()).performScrollToIndex(index)
        }
        fun click(label: String) {
            compose.onNodeWithText(label).performScrollTo().performClick()
        loaded()
        }
        fun back() {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
        }
        compose.onNodeWithText("English").performClick()
        loaded()
        at(2)
        click("1. Social Justice")
        click("1. Meaning and Need for Social Justice")
        at(6)
        click("Check your understanding")
        at(3)
        click("Accessible entrance according to need")
        at(0)
        compose.onNodeWithText("Score: 1/1", substring = true).assertExists()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("Score: 1/1", substring=true).fetchSemanticsNodes().isNotEmpty()
        }
        back()
        at(6)
        click("Exam preparation")
        compose.onAllNodesWithText("+ Model answer")[0].performScrollTo().performClick()
        loaded()
        compose.onNodeWithText("− Model answer").assertExists()
        back()
        at(6)
        click("Case studies")
        compose.onAllNodesWithText("+ Model reasoning")[0].performScrollTo().performClick()
        loaded()
        compose.onNodeWithText("− Model reasoning").assertExists()
        back()
        at(6)
        click("Decision laboratory")
        click("Survey actual use, trial a staggered opening schedule and review the results.")
        compose.onNodeWithText("Try again").performScrollTo().assertIsDisplayed()
        back()
        back()
        back()
        at(7)
        click("Constitutional literacy")
        at(1)
        compose.onNodeWithText("Preamble", substring = true).assertExists()
        back()
        at(7)
        click("Privacy and about")
        compose.onNodeWithText("reads bundled content offline", substring = true).assertExists()
        click("Clear study data")
        compose.onNodeWithText("Cancel").performClick()
        loaded()
    }

    private fun englishHome() {
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("VALUE EDUCATION").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("English").performClick()
        loaded()
    }
    private fun open(index:Int, text:String) {
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(index)
        compose.onNodeWithText(text).performScrollTo().performClick()
        loaded()
    }
    private fun pop() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }
    @Test fun majorRoutes() {
        englishHome()
        for (label in listOf("Social reformers","Glossary","All assessment questions",
                "Classroom guide","Marking guide and sources","Privacy and about","Constitutional literacy")) {
            open(7,label)
            compose.onNodeWithText("Back").assertHasClickAction().performClick()
            compose.onNodeWithText("VALUE EDUCATION").assertExists()
            open(7,label)
            systemBack()
            compose.onNodeWithText("VALUE EDUCATION").assertExists()
            open(7,label)
            edgeBack()
            compose.onNodeWithText("VALUE EDUCATION").assertExists()
        }
        open(2,"1. Social Justice")
        open(7,"Unit review quiz")
        pop()
        open(1,"1. Meaning and Need for Social Justice")
        open(6,"Revision and misconceptions")
        pop()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.onAllNodesWithText("1. Meaning and Need for Social Justice")[0].assertExists()
        open(6,"Next chapter · Parameters and Indicators of Social Justice")
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.onNodeWithText("2. Parameters and Indicators of Social Justice").assertExists()
        pop()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.onNodeWithText("1. Meaning and Need for Social Justice").assertExists()
        pop()
        pop()
        open(1,"Continue reading · Meaning and Need for Social Justice")
        compose.onNodeWithText("Bookmark").performClick()
        loaded()
        pop()
        open(1,"Bookmarks")
        open(0,"Remove bookmark")
        compose.onNodeWithText("No bookmarks yet.").assertExists()
        pop()
        compose.onNodeWithText("VALUE EDUCATION").assertExists()
    }

    @Test fun allLessons() {
        englishHome()
        val units=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets.open("content.json").bufferedReader().use {
            org.json.JSONObject(it.readText()).getJSONArray("units")
        }
        val corrections=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets.open("phase12.json").bufferedReader().use {
            org.json.JSONObject(it.readText()).getJSONObject("sections")
        }
        val started=android.os.SystemClock.elapsedRealtime()
        var maxPss=0
        var count=0
        for (i in 0 until units.length()) {
            val unit=units.getJSONObject(i)
            val unitTitle="${i+1}. "+unit.getJSONObject("title").getString("en")
            open(2+i,unitTitle)
            val chapters=unit.getJSONArray("chapters")
            for (j in 0 until chapters.length()) {
                val c=chapters.getJSONObject(j)
                val title=c.getInt("number").toString()+". "+c.getJSONObject("title").getString("en")
                open(j+1,title)
                val sections=c.getJSONArray("sections")
                for (mode in listOf("English","தமிழ்","Both")) {
                    compose.onNodeWithText(mode).performClick()
        loaded()
                    for (k in 0 until sections.length()) {
                        val section=sections.getJSONObject(k)
                        val body=corrections.optJSONObject(section.getString("id")) ?: section.getJSONObject("body")
                        val en=body.getString("en")
                        val ta=body.getString("ta")
                        val expected=when(mode) {
                            "English" -> en
                            "தமிழ்" -> ta
                            else -> en+"\n\n"+ta
                        }
                        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(k+1)
                        compose.onNodeWithTag(section.getString("id")).assertTextEquals(expected).assertIsDisplayed()
                    }
                    maxPss=maxOf(maxPss,android.os.Debug.getPss().toInt())
                    count++
                }
                compose.onNodeWithText("English").performClick()
        loaded()
                if((c.optJSONArray("evidenceLabs")?.length() ?: 0) > 0) {
                    open(sections.length()+1,"Evidence exercises")
                    pop()
                    compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
                    compose.onNodeWithText(title).assertExists()
                }
                pop()
            }
            pop()
        }
        android.util.Log.i("ReadingAudit","modes=$count elapsedMs=${android.os.SystemClock.elapsedRealtime()-started} sampledPssKiB=$maxPss heapLimit=${Runtime.getRuntime().maxMemory()}")
        org.junit.Assert.assertEquals(90,count)
    }

    @Test fun practiceAndPapers() {
        englishHome()
        open(7,"Practice and examinations")
        open(1,"Practice paper 1")
        compose.onNodeWithText("MCQ score",substring=true).assertDoesNotExist()
        open(14,"Submit paper")
        compose.onNodeWithText("MCQ score 0/10").assertExists()
        pop()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(7)
        compose.onAllNodesWithText("Concept map")[0].performScrollTo().performClick()
        loaded()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.onNodeWithText("Resource allocation").assertExists()
        pop()
        pop()
        open(2,"1. Social Justice")
        open(1,"1. Meaning and Need for Social Justice")
        open(6,"Flashcards")
        open(0,"Show answer")
        compose.onNodeWithText("Hide answer").assertHasClickAction()
        compose.onNodeWithText("Access gap").assert(
            SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Heading)
        )
        compose.onNodeWithText("தமிழ்").performClick()
        loaded()
        compose.onNodeWithText("அணுகல் இடைவெளி").assertExists()
        compose.onNodeWithText("Both").performClick()
        loaded()
        compose.onNodeWithText("Access gap\n\nஅணுகல் இடைவெளி").assertExists()
    }

    private fun edgeBack() {
        val metrics=compose.activity.resources.displayMetrics
        val x=metrics.widthPixels
        val y=metrics.heightPixels/2
        val ui=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation
        val command="input touchscreen swipe ${x-2} $y ${x/2} $y 190"
        android.os.ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand(command)).use { it.readBytes() }
        android.os.SystemClock.sleep(500)
        loaded()
    }

    @Test fun returnToChapter() {
        englishHome()
        open(2,"1. Social Justice")
        open(1,"1. Meaning and Need for Social Justice")
        for(label in listOf("Check your understanding","Exam preparation","Case studies",
            "Decision laboratory","Flashcards","Revision and misconceptions")) {
            for (method in 0..2) {
                open(6,label)
                when(method) {
                    0 -> systemBack()
                    1 -> compose.onNodeWithText("Back").performClick()
                    else -> edgeBack()
                }
                compose.onNodeWithText(label).assertExists()
            }
        }
    }

    private fun systemBack() {
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            .sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        loaded()
    }

    @Test fun unfinishedPaperAndSavedStateBudget() {
        englishHome()
        open(7,"Practice and examinations")
        open(1,"Practice paper 1")
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(11)
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("கல்வி".repeat(900))
        compose.runOnUiThread {
            val activity=compose.activity
            val ime=activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            ime.hideSoftInputFromWindow(activity.window.decorView.windowToken,0)
        }
        compose.waitForIdle()
        var savedBytes=0
        compose.runOnUiThread {
            compose.activity.stateObserver={ state ->
                val parcel=android.os.Parcel.obtain()
                try {
                    parcel.writeBundle(state)
                    savedBytes=parcel.dataSize()
                    android.util.Log.i("ReadingAudit","savedBytes="+savedBytes)
                } finally { parcel.recycle() }
            }
        }
        compose.activityRule.scenario.recreate()
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("Back").fetchSemanticsNodes().isNotEmpty()
        }
        loaded()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(11)
        compose.onNodeWithText("கல்வி".repeat(900), substring=true).assertExists()
        org.junit.Assert.assertTrue(savedBytes in 1 until 256*1024)
        compose.onNodeWithText("Back").performClick()
        compose.onNodeWithText("Keep working").performClick()
        pop()
        compose.onNodeWithText("Discard").performClick()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.onNodeWithText("Examination mode").assertExists()
    }

    @Test fun removeStudyData() {
        englishHome()
        val prefs=compose.activity.getSharedPreferences("study",0)
        prefs.edit().putString("test-key","temporary").apply()
        open(7,"Privacy and about")
        compose.onNodeWithText("rameshgascngl@gmail.com",substring=true).assertExists()
        open(0,"Clear study data")
        compose.onNodeWithText("Clear").performClick()
        compose.waitForIdle()
        org.junit.Assert.assertTrue(prefs.all.isEmpty())
    }
}
