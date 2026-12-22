package fr.paeelluu.composeunifiedsettingsui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import fr.paeelluu.compose_settings_ui.SettingsChip
import fr.paeelluu.compose_settings_ui.SettingsToggleIcon
import fr.paeelluu.compose_settings_ui.chips
import fr.paeelluu.compose_settings_ui.settingsSection
import org.junit.Rule
import org.junit.Test

class ToggleIconScreenshots {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6, renderingMode = SessionParams.RenderingMode.SHRINK)

    @Test
    fun toggleIcons() = paparazzi.snapshot {
        MaterialTheme(colorScheme = darkColorScheme()) {
            Surface {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    settingsSection {
                        listOf(true, false).forEach { on ->
                            switch("Animations", checked = on, onCheckedChange = {}, icon = { SettingsToggleIcon(on, Icons.Default.Animation) })
                        }
                        chips(
                            "Vibrate on",
                            listOf(
                                SettingsChip("Mic on", true, Icons.Default.Mic, Icons.Default.MicOff) {},
                                SettingsChip("Mic off", false, Icons.Default.Mic, Icons.Default.MicOff) {},
                                SettingsChip("Start", true, Icons.Default.Vibration) {},
                                SettingsChip("Stop", false, Icons.Default.Vibration) {},
                            )
                        )
                    }
                }
            }
        }
    }
}
