package feature.chat.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import core.designsystem.Spacing
import core.ui.model.MessageUi
import com.evmap.mobileapp.feature.chat.data.ChatMediaKind
import java.util.Locale
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Przedstawia wiadomość, załącznik i stan dostarczenia lub odczytu.
 *
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun MessageBubble(
    message: MessageUi,
    attachmentUrl: String?,
    playing: Boolean,
    onAttachmentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.m, vertical = Spacing.xs),
        horizontalArrangement = if (message.isMine) Arrangement.End else Arrangement.Start
    ) {
        // Message bubble
        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (message.isMine) 20.dp else 8.dp,
                    bottomEnd = if (message.isMine) 8.dp else 20.dp
                ),
                color = if (message.isMine) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                }
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = Spacing.m,
                        vertical = Spacing.s
                    )
                ) {
                    val attachment = message.attachment
                    val contentColor = MaterialTheme.colorScheme.onSurface
                    if (attachment?.kind == ChatMediaKind.IMAGE.name) {
                        val context = LocalContext.current
                        val request = remember(context, attachmentUrl) {
                            ImageRequest.Builder(context)
                                .data(attachmentUrl)
                                .memoryCachePolicy(CachePolicy.DISABLED)
                                .diskCachePolicy(CachePolicy.DISABLED)
                                .build()
                        }
                        AsyncImage(
                            model = request,
                            contentDescription = attachment.name,
                            modifier = Modifier
                                .size(200.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClickLabel = "Save photo", onClick = onAttachmentClick),
                            contentScale = ContentScale.Crop
                        )
                    } else if (attachment != null) {
                        val label = if (attachment.kind == ChatMediaKind.VOICE.name) {
                            val seconds = (attachment.durationMs ?: 0) / 1000
                            val action = if (playing) "Stop voice message" else "Play voice message"
                            "$action · ${String.format(Locale.getDefault(), "%d:%02d", seconds / 60, seconds % 60)}"
                        } else {
                            "Download ${attachment.name}"
                        }
                        TextButton(
                            onClick = onAttachmentClick,
                            colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
                        ) {
                            Text(label, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (!message.text.isNullOrBlank()) {
                        if (attachment != null) Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = contentColor,
                        )
                    }
                    Text(
                        Instant.ofEpochMilli(message.timestamp).atZone(ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)) +
                            if (message.isMine) if (message.isRead) " · Read" else " · Sent" else "",
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

        }

        if (message.isMine) {
            Spacer(modifier = Modifier.width(Spacing.s))
        }
    }
}
