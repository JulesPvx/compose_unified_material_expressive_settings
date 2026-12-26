package fr.paeelluu.composeunifiedsettingsui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import fr.paeelluu.compose_settings_ui.multiSelectSheet
import fr.paeelluu.compose_settings_ui.settingsSection
import org.junit.Rule
import org.junit.Test

/** The default texts of the library follow the language of the app. */
class FrenchTextsScreenshots {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "fr"),
        renderingMode = SessionParams.RenderingMode.SHRINK
    )

    @Test
    fun defaultTexts() = paparazzi.snapshot {
        MaterialTheme(colorScheme = darkColorScheme()) {
            Surface {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    settingsSection {
                        searchBar(query = "", onQueryChange = {})
                        datePicker("Date", selectedDateMillis = null, onDateSelected = {})
                        listOf(emptySet(), setOf("A"), setOf("A", "B")).forEach { selected ->
                            multiSelectSheet("Applications", listOf("A", "B"), selected, {}, key = { it }, displayText = { it })
                        }
                    }
                }
            }
        }
    }
}
