package core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role

/**
 * Wyświetla tekstową akcję o wyglądzie odnośnika.
 *
 * @param onClick akcja wykonywana po naciśnięciu elementu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val textDecoration = if (isHovered || isPressed) {
        TextDecoration.Underline
    } else {
        TextDecoration.None
    }
    
    Box(modifier.minimumInteractiveComponentSize().clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
        ) { onClick() }, contentAlignment = Alignment.Center) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            textDecoration = textDecoration
        ),
        color = MaterialTheme.colorScheme.primary
    )
    }
}
