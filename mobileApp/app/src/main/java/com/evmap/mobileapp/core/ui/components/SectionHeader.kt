package core.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import core.designsystem.Spacing

/**
 * Wyświetla nagłówek sekcji i jej akcję dodatkową.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(
            horizontal = Spacing.m,
            vertical = Spacing.s
        )
    )
}
