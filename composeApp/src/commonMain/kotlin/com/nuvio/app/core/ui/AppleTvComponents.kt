package com.nuvio.app.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Apple TV style shelf header: a bold title followed by a small chevron.
 * The whole title is the "see all" target, there is no separate pill.
 */
@Composable
internal fun AppleTvShelfHeader(
    title: String,
    modifier: Modifier = Modifier,
    onViewAllClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onViewAllClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onViewAllClick)
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f, fill = false),
            style = AppleTvStyle.title3.copy(fontWeight = FontWeight.Bold),
            color = AppleTvStyle.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (onViewAllClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = AppleTvStyle.secondaryLabel,
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(22.dp),
            )
        }
    }
}
