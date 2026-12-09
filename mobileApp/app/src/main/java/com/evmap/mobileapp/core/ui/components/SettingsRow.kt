package core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Wyświetla pozycję ustawień, która przekazuje wybraną akcję.
 *
 * @param onClick akcja wykonywana po naciśnięciu elementu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun SettingsRow(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null) {
    Surface(
        onClick = onClick, modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.padding(16.dp).heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AppIcon(AppSymbol.Next, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        }
    }
}
