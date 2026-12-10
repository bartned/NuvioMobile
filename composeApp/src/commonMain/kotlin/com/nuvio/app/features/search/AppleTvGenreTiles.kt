package com.nuvio.app.features.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.AppleTvStyle
import kotlin.math.abs

/**
 * iOS only genre grid in the spirit of the Apple TV search page. Apple uses
 * curated artwork per genre. Nuvio has none, and fetching a catalog page per
 * genre just for a picture costs a request each, so tiles use a tinted
 * gradient derived from the genre name instead.
 */
@Composable
internal fun AppleTvGenreTiles(
    genres: List<String>,
    onGenreSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 3,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        genres.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { genre ->
                    GenreTile(
                        genre = genre,
                        onClick = { onGenreSelected(genre) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun GenreTile(
    genre: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val hue = (abs(genre.lowercase().hashCode()) % 360).toFloat()
    val top = Color.hsl(hue, 0.55f, 0.42f)
    val bottom = Color.hsl((hue + 25f) % 360f, 0.60f, 0.14f)
    Box(
        modifier = modifier
            .aspectRatio(0.9f)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), shape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Text(
            text = genre,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            style = AppleTvStyle.title3.copy(fontWeight = FontWeight.Bold),
            color = AppleTvStyle.label,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
