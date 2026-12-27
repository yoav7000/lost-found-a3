package com.example.lostfound.ui.newitem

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
import com.example.lostfound.data.ItemFields
import com.example.lostfound.data.ItemRepository
import com.example.lostfound.data.validate
import com.example.lostfound.ui.form.ItemFieldsSaver
import com.example.lostfound.ui.form.ItemFormContent
import com.example.lostfound.ui.theme.LostFoundTheme

/** Screen 2, New item. Save adds the item and goes back to the list. */
class NewItemActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LostFoundTheme {
                NewItemScreen(repository = ItemRepository.shared, onDone = ::finish)
            }
        }
    }

    companion object {
        fun newIntent(context: Context) = Intent(context, NewItemActivity::class.java)
    }
}

@Composable
private fun NewItemScreen(repository: ItemRepository, onDone: () -> Unit) {
    var fields by rememberSaveable(stateSaver = ItemFieldsSaver) { mutableStateOf(ItemFields()) }
    // Errors appear only after the first Save, not while the user is still typing.
    var showErrors by rememberSaveable { mutableStateOf(false) }
    val items by repository.items.collectAsStateWithLifecycle()

    ItemFormContent(
        screenTitle = stringResource(R.string.new_item_title),
        fields = fields,
        errors = if (showErrors) validate(fields, items) else ItemErrors(),
        onFieldsChange = { fields = it },
        onSave = {
            if (validate(fields, repository.items.value).isValid) {
                repository.add(fields)
                onDone()
            } else {
                showErrors = true
            }
        },
        onBack = onDone,
    )
}
