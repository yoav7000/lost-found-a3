package com.example.lostfound.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemValidationTest {

    private val items = SampleItems.items

    @Test
    fun aTitleAndANewIdAreValid() {
        assertTrue(validate(ItemFields(title = "Keys", id = "LF-2000"), items).isValid)
    }

    @Test
    fun phoneAndLocationAreOptional() {
        assertEquals(ItemErrors(), validate(ItemFields(title = "Keys", id = "LF-2000", phone = "", location = ""), items))
    }

    @Test
    fun aBlankTitleIsRequired() {
        val errors = validate(ItemFields(title = "   ", id = "LF-2000"), items)
        assertEquals(FieldError.Required, errors.title)
        assertFalse(errors.isValid)
    }

    @Test
    fun aBlankIdIsRequired() {
        assertEquals(FieldError.Required, validate(ItemFields(title = "Keys", id = " "), items).id)
    }

    @Test
    fun anIdAnotherItemUsesIsTakenIgnoringCaseAndSpaces() {
        assertEquals(FieldError.IdTaken, validate(ItemFields(title = "Keys", id = " lf-1001 "), items).id)
    }

    @Test
    fun anItemBeingEditedMayKeepItsOwnId() {
        val item = items[0]
        assertTrue(validate(item.toFields(), items, editingKey = item.key).isValid)
    }

    @Test
    fun anItemBeingEditedCannotTakeAnotherItemsId() {
        val item = items[0]
        val fields = item.toFields().copy(id = items[1].id)
        assertEquals(FieldError.IdTaken, validate(fields, items, editingKey = item.key).id)
    }

    @Test
    fun bothErrorsAreReportedAtOnce() {
        assertEquals(ItemErrors(FieldError.Required, FieldError.Required), validate(ItemFields(), items))
    }
}
