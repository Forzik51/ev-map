package feature.map.ui.components
import androidx.compose.ui.res.stringResource
import com.evmap.mobileapp.R

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.evmap.mobileapp.feature.events.ui.displayDateTime
import com.evmap.mobileapp.feature.events.ui.displayRating
import core.designsystem.Spacing
import core.ui.model.EventUi
import core.ui.components.AppIcon
import core.ui.components.AppSymbol
import androidx.compose.foundation.BorderStroke

/**
 * Pokazuje podgląd wydarzenia wybranego na mapie i umożliwia otwarcie szczegółów.
 *
 * @param onOpenEvent akcja otwarcia szczegółów wskazanego wydarzenia.
 */
@Composable
fun MapEventPreviewCard(
    event: EventUi,
    onOpenEvent: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Card(onClick = { onOpenEvent(event.id) }, modifier = Modifier.widthIn(max = 380.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface, containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(Spacing.m), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(event.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.form_dismiss_event_preview_8ef4f3)) }
            }
            event.imageUrl?.let {
                AsyncImage(it, contentDescription = null, modifier = Modifier.fillMaxWidth().height(86.dp), contentScale = ContentScale.Crop)
            }
            Text(event.startsAt.displayDateTime(), style = MaterialTheme.typography.bodySmall)
            if (event.location.isNotBlank()) Text(event.location, style = MaterialTheme.typography.bodySmall)
            event.rating?.let {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppIcon(AppSymbol.Star, size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                    Text("${it.displayRating()} (${event.ratingCount})", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
            event.description?.takeIf(String::isNotBlank)?.let {
                Text(it, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
