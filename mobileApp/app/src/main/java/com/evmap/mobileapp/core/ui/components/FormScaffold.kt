package core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Zapewnia wspólny układ formularzy z nagłówkiem i akcją dolną.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun FormScaffold(modifier: Modifier = Modifier, bottomAction: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
        ) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp)) { content() }
            if (bottomAction != null) Box(Modifier.fillMaxWidth().padding(16.dp)) { bottomAction() }
        }
    }
}
