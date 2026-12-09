package feature.events.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import core.ui.model.EventUi

/**
 * Wyświetla wydarzenie jako element siatki.
 *
 * @param onClick akcja wykonywana po naciśnięciu elementu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun EventGridCard(event: EventUi, onClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = { onClick(event.id) }, modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(contentColor = MaterialTheme.colorScheme.onSurface, containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        EventCover(event)
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(event.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(event.startsAt, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
