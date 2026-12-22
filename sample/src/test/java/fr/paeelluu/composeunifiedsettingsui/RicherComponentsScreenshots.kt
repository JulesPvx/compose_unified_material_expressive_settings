package fr.paeelluu.composeunifiedsettingsui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.paeelluu.compose_settings_ui.BannerTone
import fr.paeelluu.compose_settings_ui.SettingsChip
import fr.paeelluu.compose_settings_ui.SettingsIcon
import fr.paeelluu.compose_settings_ui.SettingsScreen
import fr.paeelluu.compose_settings_ui.SettingsTile
import fr.paeelluu.compose_settings_ui.banner
import fr.paeelluu.compose_settings_ui.chips
import fr.paeelluu.compose_settings_ui.masterSwitch
import fr.paeelluu.compose_settings_ui.navigation
import fr.paeelluu.compose_settings_ui.segmented
import fr.paeelluu.compose_settings_ui.settingsSection
import fr.paeelluu.compose_settings_ui.switchNavigation
import fr.paeelluu.compose_settings_ui.tabs
import fr.paeelluu.compose_settings_ui.tiles
import org.junit.Rule
import org.junit.Test

class RicherComponentsScreenshots {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(screenHeight = 3200))

    @Test
    fun richerComponents() = paparazzi.snapshot {
        MaterialTheme(colorScheme = darkColorScheme()) {
            Surface(Modifier.fillMaxSize()) {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    settingsSection {
                        masterSwitch("Notifications", checked = true, onCheckedChange = {}, subtitle = "Shown in the island")
                    }
                    settingsSection(title = "Tiles", description = "Main destinations of a screen.") {
                        tiles(
                            listOf(
                                SettingsTile("Appearance", Icons.Default.Palette, "Dark · Dynamic") {},
                                SettingsTile("Size & position", Icons.Default.Straighten, "Center") {},
                                SettingsTile("Behavior", Icons.Default.Tune, "Lock screen, AOD") {},
                                SettingsTile("Quick Access", Icons.Default.Apps, "6 items") {},
                            )
                        )
                    }
                    settingsSection(title = "Rows") {
                        banner("Shizuku is not running.", title = "Action needed", tone = BannerTone.WARNING, actionLabel = "Open Shizuku")
                        navigation("Permissions", value = "2 missing", attention = true, icon = { SettingsIcon(Icons.Default.Tune) }) {}
                        switchNavigation("Quick Access", checked = true, onCheckedChange = {}, subtitle = "Swipe down on the island") {}
                        segmented("Alignment", listOf("Left", "Center", "Right"), "Center", {})
                        chips("Vibrate on", listOf(SettingsChip("Start", true) {}, SettingsChip("Pause", false) {}, SettingsChip("Finish", true) {}))
                        dependentGroup {
                            switch("Follow cutout", checked = true, onCheckedChange = {}, subtitle = "Dependent setting")
                        }
                        slider("Y offset", 18.3f, {}, valueRange = 0f..100f, steps = 99, enablePreciseControls = true, preciseStep = 0.1f, showMinMax = true)
                    }
                    settingsSection {
                        tabs(listOf("Size", "Position"), "Size", {})
                    }
                }
            }
        }
    }

    @Test
    fun settingsScreen() = paparazzi.snapshot {
        MaterialTheme(colorScheme = darkColorScheme()) {
            SettingsScreen(title = "Behavior", onBack = {}) {
                settingsSection(title = "Visibility") {
                    switch("Show on lock screen", checked = true, onCheckedChange = {})
                }
            }
        }
    }
}
