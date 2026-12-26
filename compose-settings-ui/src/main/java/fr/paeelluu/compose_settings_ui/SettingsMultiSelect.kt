/*
 * '||''''|                                                  ||                       .|'''.|            .     .    ||
 *  ||  .    ... ... ... ...  ... ..    ....   ....   ....  ...  .... ...   ....      ||..  '    ....  .||.  .||.  ...  .. ...     ... .  ....
 *  ||''|     '|..'   ||'  ||  ||' '' .|...|| ||. '  ||. '   ||   '|.  |  .|...||      ''|||.  .|...||  ||    ||    ||   ||  ||   || ||  ||. '
 *  ||         .|.    ||    |  ||     ||      . '|.. . '|..  ||    '|.|   ||         .     '|| ||       ||    ||    ||   ||  ||    |''   . '|..
 * .||.....| .|  ||.  ||...'  .||.     '|...' |'..|' |'..|' .||.    '|     '|...'    |'....|'   '|...'  '|.'  '|.' .||. .||. ||.  '||||. |'..|'
 *                    ||                                                                                                         .|....'
 *                   ''''
 *
 * Copyright (c) 2026 Jules Pouvreaux
 *
 * /home/paeelluu/StudioProjects/compose_unified_material_expressive_settings/compose-settings-ui/src/main/java/fr/paeelluu/compose_settings_ui/SettingsMultiSelect.kt
 *
 * This file is part of the Compose Unified Material Expressive Settings Library.
 * Licensed under the Proprietary License.
 * All rights reserved.
 */

package fr.paeelluu.compose_settings_ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Multiple choice among a long list (installed apps for instance). The setting stays one row
 * tall and opens a searchable bottom sheet.
 *
 * @param options Every choice.
 * @param selectedKeys Keys of the checked choices.
 * @param onSelectionChange Callback with the new set of keys.
 * @param key Stable identifier of a choice.
 * @param displayText Label of a choice, also searched.
 * @param supportingText Secondary line of a choice, also searched.
 * @param leadingContent Image of a choice.
 * @param summary Text shown on the row, built from the number of selected choices. Null for the default text.
 * @param searchPlaceholder Placeholder of the search field. Null for the default text.
 */
public fun <T> SettingsSectionScope.multiSelectSheet(
    title: String,
    options: List<T>,
    selectedKeys: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    key: (T) -> String,
    displayText: (T) -> String,
    supportingText: ((T) -> String?)? = null,
    leadingContent: (@Composable (T) -> Unit)? = null,
    summary: ((Int) -> String)? = null,
    searchPlaceholder: String? = null,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    visible: Boolean = true
) {
    val isEnabled = this.enabled && enabled
    item(visible = visible) { shape ->
        var open by rememberSaveable { mutableStateOf(false) }

        SettingsItemBase(
            title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            subtitle = {
                Text(
                    text = summary?.invoke(selectedKeys.size) ?: defaultSummary(selectedKeys.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            shape = shape,
            leadingContent = icon,
            enabled = isEnabled,
            onClick = { open = true },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) }
        )

        if (open) {
            SelectionSheet(
                title = title,
                options = options,
                selectedKeys = selectedKeys,
                onSelectionChange = onSelectionChange,
                key = key,
                displayText = displayText,
                supportingText = supportingText,
                leadingContent = leadingContent,
                searchPlaceholder = searchPlaceholder ?: stringResource(R.string.settings_ui_search),
                onDismiss = { open = false }
            )
        }
    }
}

@Composable
private fun defaultSummary(count: Int): String {
    if (count == 0) return stringResource(R.string.settings_ui_none_selected)
    return pluralStringResource(R.plurals.settings_ui_selected_count, count, count)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SelectionSheet(
    title: String,
    options: List<T>,
    selectedKeys: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    key: (T) -> String,
    displayText: (T) -> String,
    supportingText: ((T) -> String?)?,
    leadingContent: (@Composable (T) -> Unit)?,
    searchPlaceholder: String,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    // Selected first, ordered on opening only so rows do not jump while being checked.
    val ordered = remember(options) { options.sortedByDescending { key(it) in selectedKeys } }
    val shown = ordered.filter { option ->
        displayText(option).contains(query, ignoreCase = true) ||
            supportingText?.invoke(option)?.contains(query, ignoreCase = true) == true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(searchPlaceholder) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(shown, key = { key(it) }) { option ->
                    val id = key(option)
                    val checked = id in selectedKeys
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(value = checked, role = Role.Checkbox) {
                                onSelectionChange(if (it) selectedKeys + id else selectedKeys - id)
                            }
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        leadingContent?.invoke(option)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(displayText(option), style = MaterialTheme.typography.titleMedium)
                            supportingText?.invoke(option)?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Checkbox(checked = checked, onCheckedChange = null)
                    }
                }
            }
        }
    }
}
