package feature.chat.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.R
import core.ui.components.*

/**
 * Pokazuje pole wiadomości i akcje wysłania, nagrania oraz dołączenia pliku.
 *
 * @param onSend akcja wysłania przygotowanej wiadomości.
 * @param onAttach akcja otwarcia wyboru załącznika.
 */
@Composable
fun ConversationInputBar(
    text: String, onTextChange: (String) -> Unit, onSend: () -> Unit,
    onAttach: () -> Unit, onStartRecord: () -> Unit, enabled: Boolean, canSendText: Boolean,
) {
    val sendText = enabled && canSendText && text.isNotBlank()
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onAttach, enabled = enabled) { AppIcon(AppSymbol.Attach, "Attach file") }
            AppTextField(
                value = text, onValueChange = onTextChange, enabled = enabled,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp, max = 156.dp),
                placeholder = { Text(stringResource(R.string.message)) }, maxLines = 5,
                keyboardOptions = KeyboardOptions(imeAction = if (canSendText) ImeAction.Send else ImeAction.Default),
                keyboardActions = KeyboardActions(onSend = { if (sendText) onSend() }),
            )
            if (canSendText && text.isNotBlank()) FilledTonalIconButton(onClick = onSend, enabled = sendText) {
                AppIcon(AppSymbol.Send, "Send")
            } else if (canSendText) FilledTonalIconButton(onClick = onStartRecord, enabled = enabled) {
                AppIcon(AppSymbol.Mic, "Record voice message")
            }
        }
    }
}
