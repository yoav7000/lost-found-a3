package com.example.lostfound.ui.form

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lostfound.R
import com.example.lostfound.data.FieldError
import com.example.lostfound.data.ItemErrors
import com.example.lostfound.data.ItemFields
import com.example.lostfound.data.SampleItems
import com.example.lostfound.data.toFields
import com.example.lostfound.ui.common.BackTopAppBar
import com.example.lostfound.ui.common.ItemPicture
import com.example.lostfound.ui.common.TestTags
import com.example.lostfound.ui.theme.LostFoundTheme

/** Keeps the form's text across rotation and process death (an [ItemFields] is not a Bundle type). */
val ItemFieldsSaver: Saver<ItemFields, Any> = listSaver(
    save = { listOf(it.title, it.id, it.phone, it.location, it.isReturned) },
    restore = { ItemFields(it[0] as String, it[1] as String, it[2] as String, it[3] as String, it[4] as Boolean) },
)

@Composable
private fun FieldError.message(): String = when (this) {
    FieldError.Required -> stringResource(R.string.error_required)
    FieldError.IdTaken -> stringResource(R.string.error_id_taken)
}

/**
 * The form shared by New item and Edit item. Stateless: the screen owns [fields] and passes every change
 * back through [onFieldsChange]. [showReturned] adds the returned checkbox (Edit only); [onDelete] adds the
 * Delete button (Edit only).
 */
@Composable
fun ItemFormContent(
    screenTitle: String,
    fields: ItemFields,
    errors: ItemErrors,
    onFieldsChange: (ItemFields) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showReturned: Boolean = false,
    onDelete: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = { BackTopAppBar(title = screenTitle, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ItemPicture(
                modifier = Modifier
                    .size(96.dp)
                    .align(Alignment.CenterHorizontally),
                contentDescription = stringResource(R.string.item_picture),
            )
            FormField(
                value = fields.title,
                onValueChange = { onFieldsChange(fields.copy(title = it)) },
                label = stringResource(R.string.field_title),
                testTag = TestTags.FIELD_TITLE,
                error = errors.title,
                capitalization = KeyboardCapitalization.Sentences,
            )
            FormField(
                value = fields.id,
                onValueChange = { onFieldsChange(fields.copy(id = it)) },
                label = stringResource(R.string.field_id),
                testTag = TestTags.FIELD_ID,
                error = errors.id,
                capitalization = KeyboardCapitalization.Characters,
            )
            FormField(
                value = fields.phone,
                onValueChange = { onFieldsChange(fields.copy(phone = it)) },
                label = stringResource(R.string.field_phone),
                testTag = TestTags.FIELD_PHONE,
                keyboardType = KeyboardType.Phone,
            )
            FormField(
                value = fields.location,
                onValueChange = { onFieldsChange(fields.copy(location = it)) },
                label = stringResource(R.string.field_location),
                testTag = TestTags.FIELD_LOCATION,
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            )
            if (showReturned) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag(TestTags.FIELD_RETURNED)
                        .toggleable(
                            value = fields.isReturned,
                            role = Role.Checkbox,
                            onValueChange = { onFieldsChange(fields.copy(isReturned = it)) },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = fields.isReturned, onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.returned), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.save))
            }
            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.delete))
                }
            }
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String,
    error: FieldError? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error.message()) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Preview(name = "Edit, light")
@Preview(name = "Edit, dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EditFormPreview() {
    LostFoundTheme {
        ItemFormContent(
            screenTitle = "Edit item",
            fields = SampleItems.items[0].toFields(),
            errors = ItemErrors(),
            onFieldsChange = {},
            onSave = {},
            onBack = {},
            showReturned = true,
            onDelete = {},
        )
    }
}
