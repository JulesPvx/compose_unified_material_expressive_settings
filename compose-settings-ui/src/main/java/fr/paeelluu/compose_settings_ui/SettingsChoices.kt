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
 * /home/paeelluu/StudioProjects/compose_unified_material_expressive_settings/compose-settings-ui/src/main/java/fr/paeelluu/compose_settings_ui/SettingsChoices.kt
 *
 * This file is part of the Compose Unified Material Expressive Settings Library.
 * Licensed under the Proprietary License.
 * All rights reserved.
 */

package fr.paeelluu.compose_settings_ui

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * An on/off option of [chips].
 *
 * @property label Text of the chip.
 * @property selected Whether the option is on.
 * @property icon Icon of the option. Without one, a check mark marks the selected state.
 * @property offIcon Icon when the option is off. Without one, [icon] is struck through.
 * @property onSelectedChange Callback triggered when the chip is tapped.
 */
public class SettingsChip(
    public val label: String,
    public val selected: Boolean,
    public val icon: ImageVector? = null,
    public val offIcon: ImageVector? = null,
    public val onSelectedChange: (Boolean) -> Unit
)

/**
 * Several related on/off options shown as filter chips in a single setting. Prefer it over a
 * stack of switches sharing the same verb ("Vibrate on…", "Show when…").
 */
public fun SettingsSectionScope.chips(
    title: String,
    chips: List<SettingsChip>,
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    visible: Boolean = true
) {
    val isEnabled = this.enabled && enabled
    item(visible = visible) { shape ->
        TitledSetting(shape, title, subtitle, icon, isEnabled) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                chips.forEach { chip ->
                    Chip(chip.label, chip.selected, isEnabled, chip.icon, chip.offIcon) { chip.onSelectedChange(!chip.selected) }
                }
            }
        }
    }
}

/**
 * Single choice among a handful of options, all visible as chips. Use it when the labels are too
 * long or too many for [segmented].
 */
public fun <T> SettingsSectionScope.choiceChips(
    title: String,
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    displayText: (T) -> String = { it.toString() },
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    visible: Boolean = true
) {
    val isEnabled = this.enabled && enabled
    item(visible = visible) { shape ->
        TitledSetting(shape, title, subtitle, icon, isEnabled) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { option ->
                    Chip(displayText(option), option == selectedOption, isEnabled) { onOptionSelected(option) }
                }
            }
        }
    }
}

/**
 * Single choice among two to four short options, shown as a titled connected button group.
 */
public fun <T> SettingsSectionScope.segmented(
    title: String,
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    displayText: (T) -> String = { it.toString() },
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    visible: Boolean = true
) {
    val isEnabled = this.enabled && enabled
    item(visible = visible) { shape ->
        TitledSetting(shape, title, subtitle, icon, isEnabled) {
            ConnectedChoices(options, selectedOption, onOptionSelected, displayText, isEnabled)
        }
    }
}

/**
 * Page-level tabs switching between groups of settings. Meant to be the only item of an
 * untitled section.
 */
public fun <T> SettingsSectionScope.tabs(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    displayText: (T) -> String = { it.toString() }
) {
    item { _ ->
        ConnectedChoices(options, selectedOption, onOptionSelected, displayText, enabled)
    }
}

@Composable
private fun Chip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    icon: ImageVector? = null,
    offIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        enabled = enabled,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = when {
            icon != null -> {
                {
                    val colors = MaterialTheme.colorScheme
                    ToggleGlyph(
                        checked = selected,
                        icon = icon,
                        offIcon = offIcon,
                        gapColor = if (selected) colors.secondaryContainer else colors.surfaceContainer,
                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                    )
                }
            }

            selected -> {
                { Icon(Icons.Default.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }
            }

            else -> null
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> ConnectedChoices(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    displayText: (T) -> String,
    enabled: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, option ->
            ToggleButton(
                checked = option == selectedOption,
                onCheckedChange = { onOptionSelected(option) },
                enabled = enabled,
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.toggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.RadioButton }
            ) {
                Text(displayText(option), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** A setting made of a title header with a control taking the full width under it. */
@Composable
internal fun TitledSetting(
    shape: Shape,
    title: String,
    subtitle: String?,
    icon: (@Composable () -> Unit)?,
    enabled: Boolean,
    content: @Composable () -> Unit
) {
    val alpha = if (enabled) 1f else 0.38f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(SettingsDefaults.ContentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.alpha(alpha)
            ) {
                icon?.invoke()
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            content()
        }
    }
}
