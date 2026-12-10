package com.nuvio.app.features.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nuvio.app.core.ui.AppleTvListRow
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.calendar_title
import nuvio.composeapp.generated.resources.compose_settings_root_downloads_title
import org.jetbrains.compose.resources.stringResource

/**
 * iOS only: the Apple TV library opens with navigation rows ("Films",
 * "Downloaded", "Genres"). Nuvio has no such categories, so its own
 * destinations take that place: Downloads and Calendar.
 */
@Composable
internal fun AppleTvLibraryRows(
    onDownloadsClick: (() -> Unit)?,
    onCalendarClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val rows = buildList<Triple<androidx.compose.ui.graphics.vector.ImageVector, String, () -> Unit>> {
        onDownloadsClick?.let {
            add(Triple(Icons.Rounded.Download, stringResource(Res.string.compose_settings_root_downloads_title), it))
        }
        onCalendarClick?.let {
            add(Triple(Icons.Rounded.CalendarMonth, stringResource(Res.string.calendar_title), it))
        }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        rows.forEach { (icon, label, onClick) ->
            AppleTvListRow(
                icon = icon,
                label = label,
                onClick = onClick,
            )
        }
    }
}
