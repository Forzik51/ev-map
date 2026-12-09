package feature.profile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.evmap.mobileapp.R
import core.ui.components.AppButton
import core.ui.components.AppOutlinedButton

/**
 * Wyświetla dane profilu, statystyki relacji i akcje zależne od oglądanego konta.
 *
 * @param username nazwa użytkownika.
 * @param onFollowToggle akcja zaobserwowania lub przestania obserwować bieżący profil.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun ProfileHeader(
    username: String, followers: Int, following: Int, title: String?, bio: String?,
    isMe: Boolean, isFollowing: Boolean, onFollowToggle: () -> Unit, onMessage: () -> Unit,
    onOpenFollowers: () -> Unit, onOpenFollowing: () -> Unit, modifier: Modifier = Modifier,
    avatarUrl: String? = null, followEnabled: Boolean = true, messageEnabled: Boolean = true,
    openingChat: Boolean = false, onEdit: () -> Unit = {}, onSaved: () -> Unit = {},
) {
    val name = title?.takeIf { it.isNotBlank() } ?: username
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(Modifier.size(80.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                if (!avatarUrl.isNullOrBlank()) AsyncImage(avatarUrl, null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                else Box(contentAlignment = Alignment.Center) {
                    Text(name.trim().split(Regex("\\s+")).mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase(),
                        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("@${username.removePrefix("@")}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        if (!bio.isNullOrBlank()) Text(bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ProfileStat(followers, stringResource(R.string.followers), onOpenFollowers, Modifier.weight(1f))
            ProfileStat(following, stringResource(R.string.following), onOpenFollowing, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isMe) {
                AppOutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.edit)) }
                AppOutlinedButton(onClick = onSaved, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.saved)) }
            } else {
                if (isFollowing) AppOutlinedButton(onClick = onFollowToggle, enabled = followEnabled, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.following).replaceFirstChar { it.uppercaseChar() })
                } else AppButton(onClick = onFollowToggle, enabled = followEnabled, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.follow))
                }
                AppOutlinedButton(onClick = onMessage, enabled = messageEnabled, modifier = Modifier.weight(1f)) {
                    Text(if (openingChat) "Opening…" else stringResource(R.string.message))
                }
            }
        }
    }
}

/**
 * Wyświetla licznik relacji i otwiera odpowiadającą mu listę.
 *
 * @param onClick akcja wykonywana po naciśnięciu elementu.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
private fun ProfileStat(count: Int, label: String, onClick: () -> Unit, modifier: Modifier) {
    Column(modifier.clickable(onClick = onClick).heightIn(min = 48.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(count.toString(), style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
