package com.example.lostfound

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.lostfound.data.InMemoryItemRepository
import com.example.lostfound.data.SampleItems
import com.example.lostfound.ui.common.DateTimeText
import com.example.lostfound.ui.common.TestTags
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The app's one real Activity: it starts on the items list, and it can be rotated (these tests rotate it). */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun str(id: Int) = context.getString(id)

    @Before
    fun startFromTheSampleItems() {
        val container = (context.applicationContext as LostFoundApplication).container
        (container.itemRepository as InMemoryItemRepository).reset(SampleItems.fields)
        waitFor(hasTestTag(TestTags.ITEM_ROW))
    }

    @Test
    fun theAppOpensOnTheListWithThePlusButtonInTheTopBar() {
        compose.onNode(hasText(str(R.string.list_title)) and !hasTestTag(TestTags.ITEM_ROW)).assertIsDisplayed()
        compose.onNode(hasContentDescription(str(R.string.add_item))).assertIsDisplayed()
    }

    @Test
    fun inLandscapeTheDatePickerScrollsToTheLastDayOfTheMonth() {
        openPickerInLandscape(TestTags.PICK_DATE)
        val firstDay = LocalDate.now().withDayOfMonth(1)
        val lastDay = firstDay.plusMonths(1).minusDays(1)

        compose.onNode(day(firstDay)).performTouchInput { swipe(center, center - Offset(0f, 1_000f)) }
        compose.onNode(day(lastDay)).assertIsDisplayed().performClick()
        compose.onNode(hasText(str(R.string.ok)) and hasClickAction()).performClick()

        compose.onNode(hasTestTag(TestTags.FIELD_DATE)).assertTextContains(DateTimeText.date(lastDay))
    }

    @Test
    fun inLandscapeTheTimePickerShowsItsWholeDial() {
        openPickerInLandscape(TestTags.PICK_TIME)
        // 9 and 3 are the left and right ends of the clock dial.
        val nine = compose.onNode(dialNumber(9)).assertIsDisplayed().getUnclippedBoundsInRoot()
        val three = compose.onNode(dialNumber(3)).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue("The dial is only ${three.left - nine.left} wide", three.left - nine.left > 150.dp)
    }

    @Test
    fun theSavedDialogIsStillThereAfterRotation() {
        compose.onNode(hasTestTag(TestTags.ITEM_ROW) and hasText("Black umbrella")).performClick()
        waitFor(hasContentDescription(str(R.string.edit)))
        compose.onNode(hasContentDescription(str(R.string.edit))).performClick()
        waitFor(hasText(str(R.string.save)))
        compose.onNode(hasText(str(R.string.save))).performScrollTo().performClick()
        waitFor(hasTestTag(TestTags.SAVED_DIALOG))

        rotateToLandscape()

        waitFor(hasTestTag(TestTags.SAVED_DIALOG))
        compose.onNode(hasText(str(R.string.ok)) and hasClickAction()).performClick()
        waitFor(hasText(str(R.string.details_title)))
    }

    private fun openPickerInLandscape(button: String) {
        rotateToLandscape()
        waitFor(hasContentDescription(str(R.string.add_item)))
        compose.onNode(hasContentDescription(str(R.string.add_item))).performClick()
        waitFor(hasTestTag(button))
        compose.onNode(hasTestTag(button)).performScrollTo().performClick()
        waitFor(hasText(str(R.string.ok)))
    }

    private fun rotateToLandscape() {
        compose.activityRule.scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        compose.waitUntil(10_000) {
            compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }
        compose.waitForIdle()
    }

    /** A day in the date picker reads as its full date, for example "Thursday, December 31, 2026". */
    private fun day(date: LocalDate): SemanticsMatcher {
        val label = date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US))
        return (hasText(label, substring = true) or hasContentDescription(label, substring = true)) and hasClickAction()
    }

    /** An hour on the clock dial reads as "9 o'clock" (or "9 hours" on a 24-hour phone). */
    private fun dialNumber(hour: Int) = SemanticsMatcher("dial number $hour") { node ->
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.startsWith("$hour ") } == true
    }

    private fun waitFor(matcher: SemanticsMatcher) {
        compose.waitUntil(10_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }
}
