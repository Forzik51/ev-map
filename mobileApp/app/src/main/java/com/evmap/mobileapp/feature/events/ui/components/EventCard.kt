package feature.events.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.evmap.mobileapp.R
import com.evmap.mobileapp.feature.events.ui.displayRating
import core.ui.components.*
import core.ui.model.EventUi
import java.util.Locale

/**
 * Rysuje okładkę wydarzenia i opcjonalną akcję zapisania.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 * @param onSave akcja zapisu wybranej pozycji lub bieżącego formularza.
 */
@Composable
fun EventCover(event: EventUi, modifier: Modifier = Modifier, onSave: (() -> Unit)? = null) {
    var failed by remember(event.imageUrl) { mutableStateOf(false) }
    BoxWithConstraints(modifier.fillMaxWidth().aspectRatio(2f).clip(MaterialTheme.shapes.large)) {
        val coverWidth = maxWidth
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary) {
            Box {
                AsyncImage("file:///android_asset/figma/feed-imgAccentCircle.svg", null,
                    Modifier.offset(x = coverWidth * 0.684f, y = 15.dp).size(coverWidth * 0.468f))
                AsyncImage("file:///android_asset/figma/feed-imgInnerCircle.svg", null,
                    Modifier.offset(x = coverWidth * 0.774f, y = 49.dp).size(coverWidth * 0.289f))
                Text(event.title.uppercase(Locale.ROOT),
                    Modifier.align(Alignment.BottomStart).padding(20.dp).fillMaxWidth(0.6f),
                    color = MaterialTheme.colorScheme.onPrimary, fontSize = 30.sp, lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        if (!event.imageUrl.isNullOrBlank() && !failed) {
            AsyncImage(event.imageUrl, event.title, Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop, onError = { failed = true })
        }
        if (event.startsAt.isNotBlank() && event.startsAt != stringResource(R.string.no_date)) {
            Surface(Modifier.align(Alignment.TopStart).padding(12.dp),
                color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(8.dp)) {
                Text(event.startsAt.substringBefore('·').trim(), Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
        if (onSave != null) Surface(
            onClick = onSave, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(48.dp),
            shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.background,
        ) {
            Box(contentAlignment = Alignment.Center) {
                AppIcon(AppSymbol.Bookmark, stringResource(R.string.form_save_event_cf926c))
            }
        }
    }
}

/**
 * Wyświetla pełną kartę wydarzenia z akcjami otwarcia, zapisania i menu.
 *
 * @param onClick akcja wykonywana po naciśnięciu elementu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 * @param onSave akcja zapisu wybranej pozycji lub bieżącego formularza.
 */
@Composable
fun EventCard(
    event: EventUi, onClick: (String) -> Unit, modifier: Modifier = Modifier,
    onOverflow: ((String) -> Unit)? = null, onSave: ((String) -> Unit)? = null,
) {
    Card(
        onClick = { onClick(event.id) }, modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface, containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        EventCover(event, onSave = onSave?.let { { it(event.id) } })
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (event.categories.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(event.categories.first(), Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Text(event.title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp, lineHeight = 27.sp),
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            EventMeta(AppSymbol.Calendar, event.startsAt.ifBlank { stringResource(R.string.no_date) })
            if (event.location.isNotBlank()) EventMeta(AppSymbol.Pin, event.location)
            if (event.description.isNotBlank()) Text(event.description,
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(top = 4.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(event.categories.drop(1).firstOrNull().orEmpty(), Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppIcon(AppSymbol.Star, size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                    Text(if (event.rating == null) stringResource(R.string.no_ratings)
                        else event.rating.displayRating(Locale.ENGLISH),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    if (event.rating != null) Text("(${event.ratingCount})",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (event.reviewCount != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppIcon(AppSymbol.Comment, size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(event.reviewCount.toString(), style = MaterialTheme.typography.bodySmall)
                }
                if (onOverflow != null) IconButton(onClick = { onOverflow(event.id) }) {
                    Icon(Icons.Default.MoreVert, stringResource(R.string.form_more_options_86c0a3))
                }
            }
        }
    }
}

/** Wyświetla wiersz metadanych wydarzenia z ikoną i tekstem. */
@Composable
private fun EventMeta(icon: AppSymbol, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AppIcon(icon, size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Wyświetla skróconą kartę wydarzenia z możliwością przejścia do szczegółów.
 *
 * @param onClick akcja wykonywana po naciśnięciu elementu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun CompactEventCard(event: EventUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface, containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(Modifier.size(62.dp, 66.dp), shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) { AppIcon(AppSymbol.Pin, size = 28.dp) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(event.startsAt.ifBlank { stringResource(R.string.no_date) },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
