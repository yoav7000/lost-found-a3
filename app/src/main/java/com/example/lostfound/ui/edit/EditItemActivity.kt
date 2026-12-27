package com.example.lostfound.ui.edit

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lostfound.R
import com.example.lostfound.data.ItemErrors
import com.example.lostfound.data.ItemRepository
import com.example.lostfound.data.LostItem
import com.example.lostfound.data.toFields
import com.example.lostfound.data.validate
import com.example.lostfound.ui.common.EXTRA_ITEM_KEY
import com.example.lostfound.ui.form.ItemFieldsSaver
import com.example.lostfound.ui.form.ItemFormContent
import com.example.lostfound.ui.theme.LostFoundTheme

/**
 * Screen 4, Edit item. Every field can change, the visible id too; the item keeps its key, so it stays the
 * same item. Save goes back to details; Delete removes the item (details then closes itself).
 */
class EditItemActivity : ComponentActivity() {

    private val repository = ItemRepository.shared

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val item = repository.find(intent.getLongExtra(EXTRA_ITEM_KEY, NO_KEY))
        if (item == null) {
            // The item is gone (deleted, or the app was restarted): nothing to edit.
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            LostFoundTheme {
                EditItemScreen(item = item, repository = repository, onDone = ::finish)
            }
        }
    }

    companion object {
        private const val NO_KEY = -1L

        fun newIntent(context: Context, key: Long) =
            Intent(context, EditItemActivity::class.java).putExtra(EXTRA_ITEM_KEY, key)
    }
}

@Composable
private fun EditItemScreen(item: LostItem, repository: ItemRepository, onDone: () -> Unit) {
    var fields by rememberSaveable(stateSaver = ItemFieldsSaver) { mutableStateOf(item.toFields()) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    val items by repository.items.collectAsStateWithLifecycle()

    ItemFormContent(
        screenTitle = stringResource(R.string.edit_item_title),
        fields = fields,
        errors = if (showErrors) validate(fields, items, editingKey = item.key) else ItemErrors(),
        onFieldsChange = { fields = it },
        onSave = {
            if (validate(fields, repository.items.value, editingKey = item.key).isValid) {
                repository.update(item.key, fields)
                onDone()
            } else {
                showErrors = true
            }
        },
        onBack = onDone,
        showReturned = true,
        onDelete = {
            repository.delete(item.key)
            onDone()
        },
    )
}
