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
 * /home/paeelluu/StudioProjects/compose_unified_material_expressive_settings/compose-settings-ui/src/main/java/fr/paeelluu/compose_settings_ui/SettingsHighlights.kt
 *
 * This file is part of the Compose Unified Material Expressive Settings Library.
 * Licensed under the Proprietary License.
 * All rights reserved.
 */

package fr.paeelluu.compose_settings_ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Mood of a [banner]. */
public enum class BannerTone { INFO, SUCCESS, WARNING, ERROR }

/**
 * A highlighted message with an optional call to action, for states the user should notice:
 * a missing permission, a service that is not running, a recommendation.
 */
public fun SettingsSectionScope.banner(
    text: String,
    title: String? = null,
    tone: BannerTone = BannerTone.INFO,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    visible: Boolean = true,
    onAction: () -> Unit = {}
) {
    item(visible = visible) { shape ->
        val colors = MaterialTheme.colorScheme
        val (container, content) = when (tone) {
            BannerTone.INFO -> colors.secondaryContainer to colors.onSecondaryContainer
            BannerTone.SUCCESS -> colors.primaryContainer to colors.onPrimaryContainer
            BannerTone.WARNING -> colors.tertiaryContainer to colors.onTertiaryContainer
            BannerTone.ERROR -> colors.errorContainer to colors.onErrorContainer
        }
        val toneIcon = icon ?: when (tone) {
            BannerTone.INFO -> Icons.Default.Info
            BannerTone.SUCCESS -> Icons.Default.CheckCircle
            BannerTone.WARNING -> Icons.Default.Warning
            BannerTone.ERROR -> Icons.Default.Error
        }
        Surface(modifier = Modifier.fillMaxWidth(), shape = shape, color = container, contentColor = content) {
            Row(
                modifier = Modifier.padding(SettingsDefaults.ContentPadding),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(toneIcon, contentDescription = null)
                Column(modifier = Modifier.weight(1f)) {
                    if (title != null) Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                    if (actionLabel != null) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onAction,
                            colors = ButtonDefaults.buttonColors(containerColor = content, contentColor = container)
                        ) {
                            Text(actionLabel)
                        }
                    }
                }
            }
        }
    }
}

/**
 * The switch that turns a whole feature on or off, displayed as a large pill at the top of its
 * screen.
 *
 * @param shape Replaces the group's shape, for instance to stay concentric with a rounded sheet.
 * @param contentPadding Padding inside the card, to go with [shape].
 */
public fun SettingsSectionScope.masterSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    visible: Boolean = true,
    shape: Shape? = null,
    contentPadding: PaddingValues = SettingsDefaults.ContentPadding
) {
    val isEnabled = this.enabled && enabled
    val customShape = shape
    item(visible = visible) { groupShape ->
        val colors = MaterialTheme.colorScheme
        // Standalone, it is a full pill; inside a group it follows the group's shape.
        val container = if (checked) colors.primaryContainer else colors.surfaceContainerHigh
        val content = if (checked) colors.onPrimaryContainer else colors.onSurface
        Surface(modifier = Modifier.fillMaxWidth(), shape = customShape ?: groupShape, color = container, contentColor = content) {
            Row(
                modifier = Modifier
                    .toggleable(
                        value = checked,
                        enabled = isEnabled,
                        role = Role.Switch,
                        onValueChange = onCheckedChange
                    )
                    .alpha(if (isEnabled) 1f else 0.38f)
                    .padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                icon?.invoke()
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = checked, onCheckedChange = null, enabled = isEnabled)
            }
        }
    }
}

/**
 * Opens a sub-screen and shows the current state of what it contains, so the user does not have
 * to open it to know.
 *
 * @param value Short summary of the current state, replaces [subtitle] when present.
 * @param attention Whether the sub-screen needs the user's attention.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
public fun SettingsSectionScope.navigation(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    icon: (@Composable () -> Unit)? = null,
    attention: Boolean = false,
    enabled: Boolean = true,
    visible: Boolean = true,
    sharedTransitionKey: Any? = null,
    titleSharedTransitionKey: Any? = null,
    onClick: () -> Unit
) {
    val isEnabled = this.enabled && enabled
    item(visible = visible) { shape ->
        SettingsItemBase(
            title = { NavigationTitle(title, titleSharedTransitionKey, isEnabled) },
            subtitle = (value ?: subtitle)?.let { text ->
                { NavigationSubtitle(text, highlighted = value != null, attention = attention, enabled = isEnabled) }
            },
            shape = shape,
            leadingContent = icon,
            onClick = onClick,
            enabled = isEnabled,
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (attention) {
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error
                        ) {}
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            },
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            sharedTransitionKey = sharedTransitionKey
        )
    }
}

/**
 * A feature with both a quick on/off switch and a sub-screen: tapping the row opens the screen,
 * tapping the switch toggles the feature.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
public fun SettingsSectionScope.switchNavigation(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    visible: Boolean = true,
    sharedTransitionKey: Any? = null,
    titleSharedTransitionKey: Any? = null,
    onClick: () -> Unit
) {
    val isEnabled = this.enabled && enabled
    item(visible = visible) { shape ->
        SettingsItemBase(
            title = { NavigationTitle(title, titleSharedTransitionKey, isEnabled) },
            subtitle = subtitle?.let { text ->
                { NavigationSubtitle(text, highlighted = false, attention = false, enabled = isEnabled) }
            },
            shape = shape,
            leadingContent = icon,
            onClick = onClick,
            enabled = isEnabled,
            trailingContent = {
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    VerticalDivider(modifier = Modifier.fillMaxHeight())
                    Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = isEnabled)
                }
            },
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            sharedTransitionKey = sharedTransitionKey
        )
    }
}

/**
 * A destination shown as a large tile by [tiles].
 *
 * @property title Name of the destination.
 * @property icon Its icon.
 * @property value Short summary of its current state.
 */
public class SettingsTile(
    public val title: String,
    public val icon: ImageVector,
    public val value: String? = null,
    public val sharedTransitionKey: Any? = null,
    public val titleSharedTransitionKey: Any? = null,
    public val onClick: () -> Unit
)

/**
 * The main destinations of a settings screen as a two-column grid, keeping them all above the
 * fold.
 */
public fun SettingsSectionScope.tiles(tiles: List<SettingsTile>) {
    val transition = sharedTransitionScope
    val visibility = animatedVisibilityScope
    tiles.chunked(2).forEach { row ->
        item { shape ->
            Row(
                modifier = Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(SettingsDefaults.ItemSpacing)
            ) {
                row.forEachIndexed { index, tile ->
                    Tile(
                        tile = tile,
                        shape = shape.column(first = index == 0, last = index == row.lastIndex),
                        transition = transition,
                        visibility = visibility,
                        enabled = enabled,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

/** Squares off the corners a tile shares with its horizontal neighbour. */
private fun Shape.column(first: Boolean, last: Boolean): Shape {
    if (this !is RoundedCornerShape) return this
    val inner = CornerSize(4.dp)
    return copy(
        topStart = if (first) topStart else inner,
        bottomStart = if (first) bottomStart else inner,
        topEnd = if (last) topEnd else inner,
        bottomEnd = if (last) bottomEnd else inner
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Tile(
    tile: SettingsTile,
    shape: Shape,
    transition: androidx.compose.animation.SharedTransitionScope?,
    visibility: androidx.compose.animation.AnimatedVisibilityScope?,
    enabled: Boolean,
    modifier: Modifier
) {
    Surface(
        onClick = tile.onClick,
        enabled = enabled,
        modifier = modifier.shared(tile.sharedTransitionKey, transition, visibility),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .alpha(if (enabled) 1f else 0.38f)
                .padding(SettingsDefaults.ContentPadding)
        ) {
            SettingsIcon(tile.icon)
            Spacer(Modifier.height(12.dp))
            Box(Modifier.shared(tile.titleSharedTransitionKey, transition, visibility)) {
                Text(tile.title, style = MaterialTheme.typography.titleMedium)
            }
            if (tile.value != null) {
                Text(
                    text = tile.value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Modifier.shared(
    key: Any?,
    transition: androidx.compose.animation.SharedTransitionScope?,
    visibility: androidx.compose.animation.AnimatedVisibilityScope?
): Modifier {
    if (key == null || transition == null || visibility == null) return this
    return with(transition) {
        this@shared.sharedBounds(rememberSharedContentState(key = key), visibility)
    }
}

@Composable
private fun SettingsSectionScope.NavigationTitle(title: String, sharedKey: Any?, enabled: Boolean) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f),
        modifier = Modifier.shared(sharedKey, sharedTransitionScope, animatedVisibilityScope)
    )
}

@Composable
private fun NavigationSubtitle(text: String, highlighted: Boolean, attention: Boolean, enabled: Boolean) {
    val color = when {
        attention -> MaterialTheme.colorScheme.error
        highlighted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = color.copy(alpha = if (enabled) 1f else 0.38f)
    )
}
