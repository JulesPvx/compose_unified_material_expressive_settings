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
 * /home/paeelluu/StudioProjects/compose_unified_material_expressive_settings/compose-settings-ui/src/main/java/fr/paeelluu/compose_settings_ui/SettingsDefaults.kt
 *
 * This file is part of the Compose Unified Material Expressive Settings Library.
 * Licensed under the Proprietary License.
 * All rights reserved.
 */

package fr.paeelluu.compose_settings_ui

import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.getValue
import androidx.compose.material3.LocalContentColor
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Metrics shared by every setting, so that custom items line up with the built-in ones.
 */
public object SettingsDefaults {
    /** Inner padding of a setting. */
    public val ContentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 16.dp)

    /** Gap between two settings of the same group. */
    public val ItemSpacing: androidx.compose.ui.unit.Dp = 2.dp
}

/**
 * The standard leading icon of a setting: an icon inside a tinted rounded container.
 *
 * @param imageVector The icon.
 * @param modifier The [Modifier] to be applied to the container.
 * @param containerColor Background of the container.
 * @param contentColor Tint of the icon.
 */
@Composable
public fun SettingsIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Surface(
        modifier = modifier.size(40.dp),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = imageVector, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * The leading icon of a checkable setting, showing whether it is on.
 *
 * @param checked Whether the setting is on.
 * @param icon Icon when on.
 * @param offIcon Icon when off. Without one, [icon] is struck through.
 */
@Composable
public fun SettingsToggleIcon(
    checked: Boolean,
    icon: ImageVector,
    offIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (checked) colors.secondaryContainer else colors.surfaceContainerHighest,
        label = "toggle_icon_container"
    )
    val content by animateColorAsState(
        if (checked) colors.onSecondaryContainer else colors.onSurfaceVariant,
        label = "toggle_icon_content"
    )
    Surface(
        modifier = modifier.size(40.dp),
        shape = RoundedCornerShape(14.dp),
        color = container,
        contentColor = content
    ) {
        Box(contentAlignment = Alignment.Center) {
            ToggleGlyph(checked, icon, offIcon, gapColor = container, modifier = Modifier.size(22.dp))
        }
    }
}

/** [icon] when on; [offIcon], or a struck through [icon], when off. */
@Composable
internal fun ToggleGlyph(
    checked: Boolean,
    icon: ImageVector,
    offIcon: ImageVector?,
    gapColor: Color,
    modifier: Modifier = Modifier
) {
    val strike by animateFloatAsState(if (checked || offIcon != null) 0f else 1f, label = "strike")
    val tint = LocalContentColor.current
    Crossfade(targetState = checked, label = "toggle_glyph") { on ->
        Icon(
            imageVector = if (on) icon else offIcon ?: icon,
            contentDescription = null,
            modifier = modifier.drawWithContent {
                drawContent()
                if (strike == 0f) return@drawWithContent
                val start = Offset(size.width * 0.12f, size.height * 0.12f)
                val end = start + Offset(size.width * 0.76f, size.height * 0.76f) * strike
                // A wider line in the background colour keeps the stroke readable over the glyph.
                drawLine(gapColor, start, end, strokeWidth = size.width * 0.24f, cap = StrokeCap.Round)
                drawLine(tint, start, end, strokeWidth = size.width * 0.09f, cap = StrokeCap.Round)
            }
        )
    }
}
