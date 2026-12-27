package com.example.lostfound.ui.details

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lostfound.R
import com.example.lostfound.data.LostItem
import com.example.lostfound.data.SampleItems
import com.example.lostfound.ui.common.BackTopAppBar
import com.example.lostfound.ui.common.ItemPicture
import com.example.lostfound.ui.common.TestTags
import com.example.lostfound.ui.theme.LostFoundTheme

/** Screen 3, Item details. Stateless: shows [item]; the edit button goes out through [onEdit]. */
@Composable
fun ItemDetailsContent(
    item: LostItem,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopAppBar(
                title = stringResource(R.string.details_title),
                onBack = onBack,
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ItemPicture(
                modifier = Modifier.size(160.dp),
                contentDescription = stringResource(R.string.item_picture),
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag(TestTags.DETAILS_TITLE),
            )
            ReturnedChip(item.isReturned)
            Column(Modifier.padding(top = 8.dp)) {
                DetailRow(stringResource(R.string.field_id), item.id)
                HorizontalDivider()
                DetailRow(stringResource(R.string.field_phone), item.phone)
                HorizontalDivider()
                DetailRow(stringResource(R.string.field_location_short), item.location)
            }
        }
    }
}

@Composable
private fun ReturnedChip(isReturned: Boolean) {
    val label = stringResource(if (isReturned) R.string.returned else R.string.not_returned)
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(label) },
        leadingIcon = {
            Icon(if (isReturned) Icons.Filled.CheckCircle else Icons.Filled.Info, contentDescription = null)
        },
        colors = AssistChipDefaults.assistChipColors(
            disabledContainerColor = if (isReturned) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
            disabledLabelColor = MaterialTheme.colorScheme.onSurface,
            disabledLeadingIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = null,
        modifier = Modifier.testTag(TestTags.DETAILS_STATUS),
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    ListItem(
        overlineContent = { Text(label) },
        headlineContent = {
            if (value.isBlank()) {
                Text(stringResource(R.string.not_given), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text(value)
            }
        },
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ItemDetailsPreview() {
    LostFoundTheme {
        ItemDetailsContent(item = SampleItems.items[0], onBack = {}, onEdit = {})
    }
}
