package com.example.lostfound.ui.list

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lostfound.data.ItemRepository
import com.example.lostfound.ui.details.ItemDetailsActivity
import com.example.lostfound.ui.newitem.NewItemActivity
import com.example.lostfound.ui.theme.LostFoundTheme

/** Screen 1, the items list. The launcher Activity. */
class MainActivity : ComponentActivity() {

    private val repository = ItemRepository.shared

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LostFoundTheme {
                // Collecting the shared list means this screen redraws when we come back from another Activity.
                val items by repository.items.collectAsStateWithLifecycle()
                ItemListContent(
                    items = items,
                    onItemClick = { key -> startActivity(ItemDetailsActivity.newIntent(this, key)) },
                    onReturnedChange = { key, isReturned -> repository.setReturned(key, isReturned) },
                    onAddClick = { startActivity(NewItemActivity.newIntent(this)) },
                )
            }
        }
    }
}
