package com.example.lostfound.ui.details

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lostfound.data.ItemRepository
import com.example.lostfound.ui.common.EXTRA_ITEM_KEY
import com.example.lostfound.ui.edit.EditItemActivity
import com.example.lostfound.ui.theme.LostFoundTheme

/** Screen 3, Item details. Opened with the item's key; closes itself if that item is deleted. */
class ItemDetailsActivity : ComponentActivity() {

    private val repository = ItemRepository.shared

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent.getLongExtra(EXTRA_ITEM_KEY, NO_KEY)
        enableEdgeToEdge()
        setContent {
            LostFoundTheme {
                // Collect the whole list, so coming back from Edit shows the saved values.
                val items by repository.items.collectAsStateWithLifecycle()
                val item = items.firstOrNull { it.key == key }
                if (item == null) {
                    // Deleted on the Edit screen (or never existed): go back to the list.
                    LaunchedEffect(Unit) { finish() }
                } else {
                    ItemDetailsContent(
                        item = item,
                        onBack = ::finish,
                        onEdit = { startActivity(EditItemActivity.newIntent(this, key)) },
                    )
                }
            }
        }
    }

    companion object {
        private const val NO_KEY = -1L

        fun newIntent(context: Context, key: Long) =
            Intent(context, ItemDetailsActivity::class.java).putExtra(EXTRA_ITEM_KEY, key)
    }
}
