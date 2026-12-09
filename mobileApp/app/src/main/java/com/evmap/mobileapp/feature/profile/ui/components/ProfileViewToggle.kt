package feature.profile.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.evmap.mobileapp.R
import core.ui.components.AppIcon
import core.ui.components.AppSymbol

/**
 * Przełącza prezentację wydarzeń pomiędzy listą a siatką.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun ProfileViewToggle(isGrid: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier,
    title: String = stringResource(R.string.events_heading)) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        IconToggleButton(checked = !isGrid, onCheckedChange = { if (isGrid) onToggle() }) {
            AppIcon(AppSymbol.List, stringResource(R.string.form_list_view_694bbd),
                tint = if (!isGrid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconToggleButton(checked = isGrid, onCheckedChange = { if (!isGrid) onToggle() }) {
            AppIcon(AppSymbol.Grid, stringResource(R.string.form_grid_view_d44ec8),
                tint = if (isGrid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
