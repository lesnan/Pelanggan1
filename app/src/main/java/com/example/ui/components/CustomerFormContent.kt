package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerCategory
import com.example.data.TvProviders
import com.example.ui.theme.CustomerNumberTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormContent(
    category: CustomerCategory,
    isEditing: Boolean,
    label: String,
    number: String,
    note: String,
    provider: String,
    @StringRes errorResId: Int?,
    showCancelButton: Boolean,
    onLabelChange: (String) -> Unit,
    onNumberChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onProviderChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var providerExpanded by remember { mutableStateOf(false) }

    val formTitle = when {
        category == CustomerCategory.PLN && isEditing -> stringResource(R.string.form_title_edit_pln)
        category == CustomerCategory.PLN && !isEditing -> stringResource(R.string.form_title_add_pln)
        category == CustomerCategory.TV && isEditing -> stringResource(R.string.form_title_edit_tv)
        else -> stringResource(R.string.form_title_add_tv)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = formTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = label,
            onValueChange = onLabelChange,
            label = { Text(stringResource(R.string.field_label)) },
            placeholder = {
                Text(
                    if (category == CustomerCategory.PLN) {
                        stringResource(R.string.placeholder_label_pln)
                    } else {
                        stringResource(R.string.placeholder_label_tv)
                    }
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("label_input"),
        )

        AnimatedVisibility(visible = category == CustomerCategory.TV) {
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = providerExpanded,
                    onExpandedChange = { providerExpanded = !providerExpanded },
                ) {
                    OutlinedTextField(
                        value = provider,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.field_provider_tv)) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded)
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .testTag("provider_dropdown"),
                    )
                    ExposedDropdownMenu(
                        expanded = providerExpanded,
                        onDismissRequest = { providerExpanded = false },
                    ) {
                        TvProviders.options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    onProviderChange(option)
                                    providerExpanded = false
                                },
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = number,
            onValueChange = onNumberChange,
            label = {
                Text(
                    if (category == CustomerCategory.PLN) {
                        stringResource(R.string.field_no_pln)
                    } else {
                        stringResource(R.string.field_no_tv)
                    }
                )
            },
            placeholder = {
                Text(
                    if (category == CustomerCategory.PLN) {
                        stringResource(R.string.placeholder_no_pln)
                    } else {
                        stringResource(R.string.placeholder_no_tv)
                    }
                )
            },
            textStyle = CustomerNumberTextStyle.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("number_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.field_note)) },
            placeholder = { Text(stringResource(R.string.placeholder_note)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("note_input"),
        )

        if (errorResId != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(errorResId),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("form_error_text"),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onSave,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("save_button"),
            ) {
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.btn_update)
                    } else {
                        stringResource(R.string.btn_save)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (showCancelButton) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cancel_button"),
                ) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
