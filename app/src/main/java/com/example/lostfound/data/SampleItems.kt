package com.example.lostfound.data

/** Items the app starts with, so the list is not empty on first launch. Also used by previews and tests. */
object SampleItems {
    val fields = listOf(
        ItemFields("Black umbrella", "LF-1001", "050-123-4567", "Library, 2nd floor"),
        ItemFields("Student card", "LF-1002", "052-765-4321", "Cafeteria", isReturned = true),
        ItemFields("Blue water bottle", "LF-1003", "054-111-2222", "Gym lockers"),
    )

    val items = fields.mapIndexed { index, f ->
        LostItem(index + 1L, f.id, f.title, f.phone, f.location, f.isReturned)
    }
}
