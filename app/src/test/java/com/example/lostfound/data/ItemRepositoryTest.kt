package com.example.lostfound.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ItemRepositoryTest {

    private lateinit var repository: ItemRepository

    @Before
    fun setUp() {
        repository = ItemRepository(SampleItems.fields)
    }

    @Test
    fun startsWithTheInitialItemsInOrderWithDistinctKeys() {
        val items = repository.items.value
        assertEquals(listOf("LF-1001", "LF-1002", "LF-1003"), items.map { it.id })
        assertEquals(items.size, items.map { it.key }.toSet().size)
    }

    @Test
    fun addAppendsANotReturnedItemWithANewKey() {
        val added = repository.add(ItemFields("Keys", "LF-2000", "050-000-0000", "Parking lot", isReturned = false))

        val items = repository.items.value
        assertEquals(4, items.size)
        assertEquals(added, items.last())
        assertFalse(added.isReturned)
        assertTrue(repository.items.value.dropLast(1).none { it.key == added.key })
    }

    @Test
    fun addTrimsSpacesAroundFields() {
        val added = repository.add(ItemFields("  Keys ", " LF-2000 ", " 050 ", " Hall "))
        assertEquals(LostItem(added.key, "LF-2000", "Keys", "050", "Hall"), added)
    }

    @Test
    fun keysAreNeverReusedAfterDelete() {
        val last = repository.items.value.last()
        repository.delete(last.key)
        val added = repository.add(ItemFields("Keys", "LF-2000"))
        assertNotEquals(last.key, added.key)
    }

    @Test
    fun findReturnsTheItemWithThatKeyOrNull() {
        val second = repository.items.value[1]
        assertEquals(second, repository.find(second.key))
        assertNull(repository.find(999L))
    }

    @Test
    fun updateChangesEveryFieldIncludingTheIdButKeepsTheKeyAndPosition() {
        val original = repository.items.value[1]
        val fields = ItemFields("Student card (blue)", "LF-9999", "053-000-0000", "Front desk", isReturned = false)

        assertTrue(repository.update(original.key, fields))

        val updated = repository.items.value[1]
        assertEquals(LostItem(original.key, "LF-9999", "Student card (blue)", "053-000-0000", "Front desk", false), updated)
        assertEquals(updated, repository.find(original.key))
        assertEquals(3, repository.items.value.size)
    }

    @Test
    fun updateLeavesTheOtherItemsAlone() {
        val before = repository.items.value
        repository.update(before[0].key, ItemFields("Changed", "LF-0"))
        assertEquals(before.drop(1), repository.items.value.drop(1))
    }

    @Test
    fun updateOfAMissingKeyChangesNothing() {
        val before = repository.items.value
        assertFalse(repository.update(999L, ItemFields("X", "Y")))
        assertEquals(before, repository.items.value)
    }

    @Test
    fun deleteRemovesOnlyThatItem() {
        val (first, second, third) = repository.items.value
        assertTrue(repository.delete(second.key))
        assertEquals(listOf(first, third), repository.items.value)
        assertNull(repository.find(second.key))
        assertFalse(repository.delete(second.key))
    }

    @Test
    fun toggleReturnedFlipsOnlyThatItem() {
        val first = repository.items.value[0]
        assertFalse(first.isReturned)

        repository.toggleReturned(first.key)
        assertTrue(repository.find(first.key)!!.isReturned)
        assertTrue(repository.items.value[1].isReturned) // sample item 2 starts returned and is untouched
        assertFalse(repository.items.value[2].isReturned)

        repository.toggleReturned(first.key)
        assertFalse(repository.find(first.key)!!.isReturned)
    }

    @Test
    fun setReturnedSetsTheValue() {
        val key = repository.items.value[0].key
        repository.setReturned(key, true)
        repository.setReturned(key, true)
        assertTrue(repository.find(key)!!.isReturned)
        repository.setReturned(key, false)
        assertFalse(repository.find(key)!!.isReturned)
    }

    @Test
    fun everyChangePublishesANewList() {
        val before = repository.items.value
        repository.toggleReturned(before[0].key)
        val after = repository.items.value
        assertTrue(before !== after)
        assertFalse(before[0].isReturned) // the old list is not changed in place
    }

    @Test
    fun resetRestoresTheGivenItemsWithNewKeys() {
        val oldKeys = repository.items.value.map { it.key }.toSet()
        repository.delete(repository.items.value[0].key)
        repository.add(ItemFields("Keys", "LF-2000"))

        repository.reset(SampleItems.fields)

        val items = repository.items.value
        assertEquals(listOf("LF-1001", "LF-1002", "LF-1003"), items.map { it.id })
        assertEquals(SampleItems.fields, items.map { it.toFields() })
        assertTrue(items.none { it.key in oldKeys }) // keys are still never reused
    }
}
