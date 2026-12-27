package com.example.lostfound.data

/**
 * One reported item.
 *
 * [key] is the item's identity: the repository assigns it once and never changes it. Screens and Intents
 * use the key. [id] is the visible id that the user types and may edit, so it is just another field.
 */
data class LostItem(
    val key: Long,
    val id: String,
    val title: String,
    val phone: String,
    val location: String,
    val isReturned: Boolean = false,
)

/** What the user typed into the New item or Edit item form. */
data class ItemFields(
    val title: String = "",
    val id: String = "",
    val phone: String = "",
    val location: String = "",
    val isReturned: Boolean = false,
)

fun LostItem.toFields() = ItemFields(title, id, phone, location, isReturned)
