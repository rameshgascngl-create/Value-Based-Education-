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
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun launchAndOpenSearch() {
        compose.waitUntil(20000) {
            compose.onAllNodesWithText("VALUE EDUCATION").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("English", ignoreCase = false).performClick()
        compose.onNodeWithText("Search all chapters").performClick()
        compose.onNodeWithText("Search English or Tamil").assertIsDisplayed()
    }

    @Test fun tamilSearchAndProgressSurviveNavigation() {
        compose.waitUntil(30000) {
            compose.onAllNodesWithText("VALUE EDUCATION").fetchSemanticsNodes().isNotEmpty()
        }
        fun click(label: String) {
            compose.onNodeWithText(label).performScrollTo().performClick()
        }
        fun back() = compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        val title = "சமூக நீதியின் பொருளும் தேவையும்"
        compose.onNodeWithText("English").performClick()
        click("Search all chapters")
        compose.onNode(hasSetTextAction()).performTextInput(java.text.Normalizer.normalize(title, java.text.Normalizer.Form.NFD))
        click("Meaning and Need for Social Justice")
        compose.onNodeWithText("தமிழ்").performClick()
        compose.onNodeWithText("1. $title").assertExists()
        compose.onNodeWithText("Both").performClick()
        compose.onNodeWithText("1. Meaning and Need for Social Justice\n\n$title").assertExists()
        compose.onNodeWithText("English").performClick()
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
        }
        fun back() {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
        }
        compose.onNodeWithText("English").performClick()
        at(2)
        click("1. Social Justice")
        click("1. Meaning and Need for Social Justice")
        at(6)
        click("Check your understanding")
        at(3)
        click("Accessible entrance according to need")
        at(0)
        compose.onNodeWithText("Score: 1/1", substring = true).assertExists()
        back()
        at(6)
        click("Exam preparation")
        compose.onAllNodesWithText("+ Model answer")[0].performScrollTo().performClick()
        compose.onNodeWithText("− Model answer").assertExists()
        back()
        at(6)
        click("Case studies")
        compose.onAllNodesWithText("+ Model reasoning")[0].performScrollTo().performClick()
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
    }
}
