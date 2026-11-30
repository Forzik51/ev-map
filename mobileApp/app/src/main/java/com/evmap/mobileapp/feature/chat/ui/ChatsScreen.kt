package feature.chat.ui

import androidx.compose.ui.res.stringResource
import com.evmap.mobileapp.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.core.ui.model.ChatsUiState
import core.designsystem.Spacing
import core.ui.components.*
import feature.chat.ui.components.ChatRow
import feature.explore.ExploreFeature

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(
    ui: ChatsUiState,
    onOpenChat: (String) -> Unit,
    onEnterSelectMode: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onDeleteSelected: () -> Unit,
    onExitSelectMode: () -> Unit,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    error: String? = null,
    onRetry: () -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    var unreadOnly by rememberSaveable { mutableStateOf(false) }
    val visible = ui.items.filter {
        (!unreadOnly || it.unreadCount > 0) &&
            (it.name.contains(query, true) || it.lastMessage.orEmpty().contains(query, true))
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (ui.isSelecting) "Select chats" else "Chats", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {
                    if (ui.isSelecting) IconButton(onClick = onExitSelectMode) { AppIcon(AppSymbol.Back, "Exit selection mode") }
                },
                actions = {
                    if (!ui.isSelecting) {
                        IconButton(onClick = { onNavigate(ExploreFeature.peopleRoute()) }) { AppIcon(AppSymbol.Create, "New message") }
                        IconButton(onClick = onEnterSelectMode) { AppIcon(AppSymbol.More, "Select chats") }
                    }
                },
            )
        },
        bottomBar = { AppBottomBar(currentRoute, onNavigate) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (ui.isSelecting) {
                AppButton(
                    onClick = onDeleteSelected, enabled = ui.selection.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.m, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.Delete, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ui_delete_selected_8516a))
                }
            } else {
                SearchField(query, { query = it }, "Search conversations",
                    modifier = Modifier.padding(horizontal = Spacing.m))
                Row(Modifier.padding(horizontal = Spacing.m, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryChip("All", !unreadOnly, { unreadOnly = false })
                    CategoryChip("Unread", unreadOnly, { unreadOnly = true })
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (error != null) {
                Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.m), verticalAlignment = Alignment.CenterVertically) {
                    Text(error, Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetry) { Text(stringResource(R.string.form_retry_9f5cd8)) }
                }
            }
            if (!loading && error == null && visible.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppIcon(AppSymbol.Chats, size = 36.dp, tint = MaterialTheme.colorScheme.primary)
                    Text(if (ui.items.isEmpty()) "No chats yet" else "No matching conversations", style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.ui_find_someone_and_start_a_conversation_549f6), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AppOutlinedButton(onClick = { onNavigate(ExploreFeature.peopleRoute()) }) { Text(stringResource(R.string.ui_find_people_b0778)) }
                }
            }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = Spacing.m, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { item ->
                    ChatRow(item.avatarUrl, item.name, item.lastMessage.orEmpty(), item.lastMessageTime, item.unreadCount,
                        selected = item.id in ui.selection, selectionMode = ui.isSelecting,
                        onClick = { if (ui.isSelecting) onToggleSelect(item.id) else onOpenChat(item.id) },
                        onLongPress = {
                            if (!ui.isSelecting) { onEnterSelectMode(); onToggleSelect(item.id) }
                        },
                        onToggleSelect = { onToggleSelect(item.id) })
                }
            }
        }
    }
}
