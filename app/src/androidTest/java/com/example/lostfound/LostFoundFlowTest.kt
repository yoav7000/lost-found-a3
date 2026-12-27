package com.example.lostfound

import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.lostfound.data.ItemRepository
import com.example.lostfound.data.LostItem
import com.example.lostfound.data.SampleItems
import com.example.lostfound.data.toFields
import com.example.lostfound.ui.common.TestTags
import com.example.lostfound.ui.list.MainActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The A2 flows on a real device, through the real Intents between the four Activities.
 *
 * The test starts at the launcher ([MainActivity]) with [ActivityScenario] and taps its way to the other
 * screens, so every screen change is a real `startActivity` or `finish`. [createEmptyComposeRule] sees the
 * Compose content of every Activity in the app, so each step first waits for the screen it expects. The
 * screen underneath (for example the list under Details) may still be in the tree, so nodes that show on
 * both are found by test tag.
 */
@RunWith(AndroidJUnit4::class)
class LostFoundFlowTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val repository = ItemRepository.shared
    private lateinit var scenario: ActivityScenario<MainActivity>

    private fun str(@StringRes id: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    @Before
    fun setUp() {
        // Every test starts from the three sample items, whatever the test before it changed.
        repository.reset(SampleItems.fields)
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitForScreen(R.string.list_title)
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    // ---- 1. The list ----

    @Test
    fun listShowsEverySampleItemWithPictureTitleIdAndReturnedCheckbox() {
        compose.waitUntil(TIMEOUT) { compose.onAllNodesWithTag(TestTags.ITEM_ROW).fetchSemanticsNodes().size == 3 }
        for (item in repository.items.value) {
            row(item).assertIsDisplayed()
            compose.onNode(
                hasTestTag(TestTags.LIST_PICTURE) and hasAnySibling(hasText(item.title)),
                useUnmergedTree = true,
            ).assertIsDisplayed()
            checkbox(item.title).assertIsDisplayed()
            if (item.isReturned) checkbox(item.title).assertIsOn() else checkbox(item.title).assertIsOff()
        }
    }

    // ---- 2. The returned checkbox ----

    @Test
    fun tappingTheCheckboxTogglesReturnedAndDetailsShowsTheNewStatus() {
        val umbrella = repository.items.value[0] // starts not returned
        checkbox(umbrella.title).assertIsOff().performClick()
        checkbox(umbrella.title).assertIsOn()
        assertEquals(true, repository.find(umbrella.key)?.isReturned)

        row(umbrella).performClick()
        waitForScreen(R.string.details_title)
        compose.onNode(hasTestTag(TestTags.DETAILS_STATUS)).assertTextEquals(str(R.string.returned))

        // And back off again: the list and details agree the other way too.
        Espresso.pressBack()
        waitForScreenGone(R.string.details_title)
        checkbox(umbrella.title).performClick()
        checkbox(umbrella.title).assertIsOff()
        row(umbrella).performClick()
        waitForScreen(R.string.details_title)
        compose.onNode(hasTestTag(TestTags.DETAILS_STATUS)).assertTextEquals(str(R.string.not_returned))
    }

    // ---- 3. Row opens that item's details ----

    @Test
    fun tappingARowOpensTheDetailsOfThatItem() {
        for (item in repository.items.value) {
            row(item).performClick()
            waitForScreen(R.string.details_title)
            compose.onNode(hasTestTag(TestTags.DETAILS_TITLE)).assertTextEquals(item.title)
            compose.onNode(hasText(item.id)).assertIsDisplayed()
            compose.onNode(hasText(item.phone)).assertIsDisplayed()
            compose.onNode(hasText(item.location)).assertIsDisplayed()
            val status = if (item.isReturned) R.string.returned else R.string.not_returned
            compose.onNode(hasTestTag(TestTags.DETAILS_STATUS)).assertTextEquals(str(status))

            Espresso.pressBack()
            waitForScreenGone(R.string.details_title)
        }
    }

    // ---- 4. New item ----

    @Test
    fun addingANewItemFromTheListShowsItAtTheEndOfTheList() {
        compose.onNode(hasContentDescription(str(R.string.add_item))).performClick()
        waitForScreen(R.string.new_item_title)
        field(TestTags.FIELD_TITLE).performTextReplacement("Red scarf")
        field(TestTags.FIELD_ID).performTextReplacement("LF-2001")
        field(TestTags.FIELD_PHONE).performTextReplacement("050-999-8888")
        field(TestTags.FIELD_LOCATION).performTextReplacement("Lecture hall 3")
        clickText(R.string.save)

        waitForScreenGone(R.string.new_item_title)
        val items = repository.items.value
        assertEquals(4, items.size)
        val added = items.last()
        assertEquals("Red scarf", added.title)
        assertEquals("LF-2001", added.id)
        assertEquals(false, added.isReturned)
        row(added).assertIsDisplayed()
        checkbox(added.title).assertIsOff()
    }

    @Test
    fun anEmptyTitleBlocksSavingAndShowsTheError() {
        compose.onNode(hasContentDescription(str(R.string.add_item))).performClick()
        waitForScreen(R.string.new_item_title)
        field(TestTags.FIELD_ID).performTextReplacement("LF-2002")
        clickText(R.string.save)

        // Still on New item, with the error under the title, and nothing saved.
        compose.onNode(hasText(str(R.string.error_required))).assertIsDisplayed()
        compose.onNode(hasText(str(R.string.new_item_title))).assertIsDisplayed()
        assertEquals(3, repository.items.value.size)

        // An id another item already uses is rejected too.
        field(TestTags.FIELD_TITLE).performTextReplacement("Red scarf")
        field(TestTags.FIELD_ID).performTextReplacement("LF-1001")
        clickText(R.string.save)
        compose.onNode(hasText(str(R.string.error_id_taken))).assertIsDisplayed()
        compose.onNode(hasText(str(R.string.new_item_title))).assertIsDisplayed()
        assertEquals(3, repository.items.value.size)

        // Back leaves without saving. The first back would only close the keyboard, so close it first.
        Espresso.closeSoftKeyboard()
        Espresso.pressBack()
        waitForScreenGone(R.string.new_item_title)
        assertEquals(3, repository.items.value.size)
        compose.onNode(hasTestTag(TestTags.ITEM_ROW) and hasText("Red scarf")).assertDoesNotExist()
    }

    // ---- 5. Edit ----

    @Test
    fun editingEveryFieldIncludingTheIdUpdatesDetailsAndTheList() {
        val bottle = repository.items.value[2] // "Blue water bottle", not returned
        row(bottle).performClick()
        waitForScreen(R.string.details_title)
        compose.onNode(hasContentDescription(str(R.string.edit))).performClick()
        waitForScreen(R.string.edit_item_title)

        field(TestTags.FIELD_TITLE).performTextReplacement("Green water bottle")
        field(TestTags.FIELD_ID).performTextReplacement("LF-3003")
        field(TestTags.FIELD_PHONE).performTextReplacement("053-000-1111")
        field(TestTags.FIELD_LOCATION).performTextReplacement("Main entrance")
        compose.onNode(hasTestTag(TestTags.FIELD_RETURNED)).performScrollTo().assertIsOff().performClick()
        compose.onNode(hasTestTag(TestTags.FIELD_RETURNED)).assertIsOn()
        clickText(R.string.save)

        // Save goes back to details, which shows the new values.
        waitForScreenGone(R.string.edit_item_title)
        waitForScreen(R.string.details_title)
        compose.onNode(hasTestTag(TestTags.DETAILS_TITLE)).assertTextEquals("Green water bottle")
        compose.onNode(hasText("LF-3003")).assertIsDisplayed()
        compose.onNode(hasText("053-000-1111")).assertIsDisplayed()
        compose.onNode(hasText("Main entrance")).assertIsDisplayed()
        compose.onNode(hasTestTag(TestTags.DETAILS_STATUS)).assertTextEquals(str(R.string.returned))

        // Same item: same key, same place in the list, new values.
        val updated = repository.find(bottle.key)
        assertNotNull(updated)
        assertEquals(
            LostItem(bottle.key, "LF-3003", "Green water bottle", "053-000-1111", "Main entrance", true),
            updated,
        )
        assertEquals(bottle.key, repository.items.value[2].key)

        // The app bar's back arrow returns to the list, which shows the new values too.
        compose.onNode(hasContentDescription(str(R.string.back))).performClick()
        waitForScreenGone(R.string.details_title)
        row(updated!!).assertIsDisplayed()
        checkbox("Green water bottle").assertIsOn()
        compose.onNode(hasTestTag(TestTags.ITEM_ROW) and hasText(bottle.title)).assertDoesNotExist()
    }

    // ---- 6. Delete ----

    @Test
    fun deletingFromEditRemovesTheItemAndClosesDetails() {
        val card = repository.items.value[1] // "Student card"
        row(card).performClick()
        waitForScreen(R.string.details_title)
        compose.onNode(hasContentDescription(str(R.string.edit))).performClick()
        waitForScreen(R.string.edit_item_title)
        clickText(R.string.delete)

        // Edit and Details both close: we are back on the list, without the item.
        waitForScreenGone(R.string.edit_item_title)
        waitForScreenGone(R.string.details_title)
        compose.onNode(hasText(str(R.string.list_title))).assertIsDisplayed()
        assertNull(repository.find(card.key))
        compose.onNode(hasTestTag(TestTags.ITEM_ROW) and hasText(card.title)).assertDoesNotExist()
        assertEquals(2, compose.onAllNodesWithTag(TestTags.ITEM_ROW).fetchSemanticsNodes().size)
    }

    // ---- 7. Back navigation ----

    @Test
    fun backFromEveryScreenReturnsToTheList() {
        val umbrella = repository.items.value[0]

        // System back from New item.
        compose.onNode(hasContentDescription(str(R.string.add_item))).performClick()
        waitForScreen(R.string.new_item_title)
        Espresso.pressBack()
        waitForScreenGone(R.string.new_item_title)
        compose.onNode(hasText(str(R.string.list_title))).assertIsDisplayed()

        // App bar back from New item.
        compose.onNode(hasContentDescription(str(R.string.add_item))).performClick()
        waitForScreen(R.string.new_item_title)
        compose.onNode(hasContentDescription(str(R.string.back))).performClick()
        waitForScreenGone(R.string.new_item_title)

        // Details -> Edit, then back twice: Edit -> Details -> List, nothing changed.
        row(umbrella).performClick()
        waitForScreen(R.string.details_title)
        compose.onNode(hasContentDescription(str(R.string.edit))).performClick()
        waitForScreen(R.string.edit_item_title)
        Espresso.pressBack()
        waitForScreenGone(R.string.edit_item_title)
        compose.onNode(hasTestTag(TestTags.DETAILS_TITLE)).assertTextEquals(umbrella.title)
        compose.onNode(hasContentDescription(str(R.string.back))).performClick()
        waitForScreenGone(R.string.details_title)
        compose.onNode(hasText(str(R.string.list_title))).assertIsDisplayed()
        assertEquals(SampleItems.fields, repository.items.value.map { it.toFields() })
    }

    // ---- Helpers ----

    private fun row(item: LostItem): SemanticsNodeInteraction =
        compose.onNode(hasTestTag(TestTags.ITEM_ROW) and hasText(item.title) and hasText(str(R.string.item_id_label, item.id)))

    private fun checkbox(title: String): SemanticsNodeInteraction =
        compose.onNode(hasContentDescription(str(R.string.mark_returned, title)))

    private fun field(tag: String): SemanticsNodeInteraction = compose.onNode(hasTestTag(tag))

    private fun clickText(@StringRes id: Int) {
        compose.onNode(hasText(str(id))).performScrollTo().performClick()
    }

    private fun hasScreenTitle(@StringRes id: Int): SemanticsMatcher = hasText(str(id))

    /** Waits until the screen with this top bar title is showing (a new Activity takes a moment to start). */
    private fun waitForScreen(@StringRes title: Int) {
        compose.waitUntil(TIMEOUT) { compose.onAllNodes(hasScreenTitle(title)).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Waits until the screen with this top bar title has closed (its Activity finished). */
    private fun waitForScreenGone(@StringRes title: Int) {
        compose.waitUntil(TIMEOUT) { compose.onAllNodes(hasScreenTitle(title)).fetchSemanticsNodes().isEmpty() }
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
