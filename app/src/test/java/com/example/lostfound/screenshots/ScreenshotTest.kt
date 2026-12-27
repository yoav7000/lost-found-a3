package com.example.lostfound.screenshots

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.example.lostfound.data.FieldError
import com.example.lostfound.data.ItemErrors
import com.example.lostfound.data.ItemFields
import com.example.lostfound.data.SampleItems
import com.example.lostfound.data.toFields
import com.example.lostfound.ui.details.ItemDetailsContent
import com.example.lostfound.ui.form.ItemFormContent
import com.example.lostfound.ui.list.ItemListContent
import com.example.lostfound.ui.theme.LostFoundTheme
import org.junit.Rule
import org.junit.Test

/**
 * Renders each screen's content composable with sample data, in light and dark, without an emulator.
 * CI publishes the PNGs on the "screenshots" branch. Method names have no underscores: the CI step keeps only
 * the part of the file name after the method name.
 */
class ScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6,
        theme = "android:Theme.Material.Light.NoActionBar",
        maxPercentDifference = 0.5,
    )

    private fun lightAndDark(name: String, content: @Composable () -> Unit) {
        paparazzi.snapshot("${name}_light") { LostFoundTheme(darkTheme = false) { content() } }
        paparazzi.snapshot("${name}_dark") { LostFoundTheme(darkTheme = true) { content() } }
    }

    @Test
    fun itemsList() = lightAndDark("01_list") {
        ItemListContent(items = SampleItems.items, onItemClick = {}, onReturnedChange = { _, _ -> }, onAddClick = {})
    }

    @Test
    fun itemsListEmpty() = lightAndDark("02_list_empty") {
        ItemListContent(items = emptyList(), onItemClick = {}, onReturnedChange = { _, _ -> }, onAddClick = {})
    }

    @Test
    fun newItem() = lightAndDark("03_new_item") {
        ItemFormContent(
            screenTitle = "New item",
            fields = ItemFields(title = "Keys on a red ring", id = "LF-2000", location = "Parking lot B"),
            errors = ItemErrors(),
            onFieldsChange = {},
            onSave = {},
            onBack = {},
        )
    }

    @Test
    fun newItemErrors() = lightAndDark("04_new_item_errors") {
        ItemFormContent(
            screenTitle = "New item",
            fields = ItemFields(id = "LF-1001"),
            errors = ItemErrors(title = FieldError.Required, id = FieldError.IdTaken),
            onFieldsChange = {},
            onSave = {},
            onBack = {},
        )
    }

    @Test
    fun itemDetails() = lightAndDark("05_details") {
        ItemDetailsContent(item = SampleItems.items[0], onBack = {}, onEdit = {})
    }

    @Test
    fun itemDetailsReturned() = lightAndDark("06_details_returned") {
        ItemDetailsContent(item = SampleItems.items[1].copy(location = ""), onBack = {}, onEdit = {})
    }

    @Test
    fun editItem() = lightAndDark("07_edit") {
        ItemFormContent(
            screenTitle = "Edit item",
            fields = SampleItems.items[1].toFields(),
            errors = ItemErrors(),
            onFieldsChange = {},
            onSave = {},
            onBack = {},
            showReturned = true,
            onDelete = {},
        )
    }
}
