package com.example.lostfound.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The in-memory "database": every item, kept while the app runs and gone when it closes.
 *
 * Each change replaces the whole list, so every screen that collects [items] redraws, also when the user
 * comes back to it from another Activity. All lookups and changes go by [LostItem.key].
 */
class ItemRepository(initial: List<ItemFields> = emptyList()) {

    private var nextKey = 1L
    private val _items = MutableStateFlow(initial.map { it.toItem(nextKey++) })

    val items: StateFlow<List<LostItem>> = _items.asStateFlow()

    fun find(key: Long): LostItem? = _items.value.firstOrNull { it.key == key }

    /** Adds a new item at the end of the list and returns it with its new key. */
    fun add(fields: ItemFields): LostItem {
        val item = fields.toItem(nextKey++)
        _items.update { it + item }
        return item
    }

    /** Replaces every field of the item with this key. The key itself never changes. */
    fun update(key: Long, fields: ItemFields): Boolean {
        if (find(key) == null) return false
        _items.update { list -> list.map { if (it.key == key) fields.toItem(key) else it } }
        return true
    }

    fun delete(key: Long): Boolean {
        if (find(key) == null) return false
        _items.update { list -> list.filterNot { it.key == key } }
        return true
    }

    fun setReturned(key: Long, isReturned: Boolean) {
        _items.update { list -> list.map { if (it.key == key) it.copy(isReturned = isReturned) else it } }
    }

    fun toggleReturned(key: Long) {
        val item = find(key) ?: return
        setReturned(key, !item.isReturned)
    }

    /**
     * Replaces every item with [fields], in order, as if the app had just started. New keys continue from the
     * last one, so a key is still never reused. Used by the instrumented tests, which share [shared].
     */
    fun reset(fields: List<ItemFields>) {
        _items.value = fields.map { it.toItem(nextKey++) }
    }

    private fun ItemFields.toItem(key: Long) = LostItem(
        key = key,
        id = id.trim(),
        title = title.trim(),
        phone = phone.trim(),
        location = location.trim(),
        isReturned = isReturned,
    )

    companion object {
        /** The one repository that every Activity in the app shares. */
        val shared = ItemRepository(SampleItems.fields)
    }
}
