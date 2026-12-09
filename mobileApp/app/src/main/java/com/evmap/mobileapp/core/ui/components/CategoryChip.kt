package core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Rysuje wybieralną kategorię z wyróżnieniem zaznaczenia.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun CategoryChip(
    text: String, selected: Boolean, onToggle: () -> Unit, enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onToggle, enabled = enabled,
        modifier = modifier.minimumInteractiveComponentSize()
            .semantics { this.selected = selected; role = Role.Checkbox },
        shape = RoundedCornerShape(20.dp),
        color = if (selected) colors.primary else colors.surfaceContainer,
        contentColor = (if (selected) colors.onPrimary else colors.onSurfaceVariant)
            .copy(alpha = if (enabled) 1f else 0.38f),
        border = BorderStroke(1.dp, (if (selected) colors.primary else colors.outline)
            .copy(alpha = if (enabled) 1f else 0.38f)),
    ) {
        Box(Modifier.defaultMinSize(minWidth = 40.dp, minHeight = 40.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}

