package feature.profile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.evmap.mobileapp.R
import com.evmap.mobileapp.core.data.remote.toUserMessage
import core.ui.components.*
import core.ui.model.FeedItemUi
import core.ui.model.ProfileUiState
import feature.events.ui.components.EventCard
import feature.events.ui.components.EventGridCard
import feature.profile.ui.components.ProfileHeader
import feature.profile.ui.components.ProfileViewToggle

/**
 * Wyświetla profil i wydarzenia, pozwalając zmienić sposób prezentacji.
 *
 * @param onFollowToggle akcja zaobserwowania lub przestania obserwować bieżący profil.
 * @param onNavigateUp akcja powrotu w grafie nawigacji.
 * @param onNavigate akcja przejścia do wskazanej trasy.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 * @param onRetry akcja ponowienia nieudanego pobrania.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    ui: ProfileUiState, events: LazyPagingItems<FeedItemUi>, onFollowToggle: () -> Unit,
    onMessage: () -> Unit, onOpenItem: (String) -> Unit, onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit, onToggleView: () -> Unit, onNavigateUp: () -> Unit,
    currentRoute: String? = "profile", onNavigate: (String) -> Unit = {}, modifier: Modifier = Modifier,
    onSaveItem: ((String) -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(
            title = { Text(stringResource(if (ui.isMe) R.string.my_profile else R.string.nav_profile)) },
            navigationIcon = { if (!ui.isMe) IconButton(onClick = onNavigateUp) { AppIcon(AppSymbol.Back, stringResource(R.string.form_back_b52b36)) } },
            actions = { if (ui.isMe) IconButton(onClick = { onNavigate("settings") }) { AppIcon(AppSymbol.Settings, stringResource(R.string.form_settings_c7f73b)) } },
        ) },
        bottomBar = { AppBottomBar(currentRoute, onNavigate) },
    ) { padding ->
        val user = ui.user
        if (user == null) {
            Box(Modifier.fillMaxSize().padding(padding).padding(16.dp), contentAlignment = Alignment.Center) {
                if (ui.isLoading) CircularProgressIndicator()
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(ui.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    onRetry?.let { TextButton(onClick = it) { Text(stringResource(R.string.form_retry_9f5cd8)) } }
                }
            }
        } else {
            val header: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProfileHeader(
                        username = user.username, followers = user.followers, following = user.following,
                        title = user.title, bio = user.bio, isMe = ui.isMe, isFollowing = ui.isFollowing,
                        onFollowToggle = onFollowToggle, onMessage = onMessage,
                        onOpenFollowers = onOpenFollowers, onOpenFollowing = onOpenFollowing,
                        avatarUrl = user.avatarUrl, followEnabled = ui.followStatusAvailable && !ui.isLoading && !ui.isChangingFollow,
                        messageEnabled = !ui.isLoading && !ui.openingChat, openingChat = ui.openingChat,
                        onEdit = { onNavigate("profile/edit") }, onSaved = { onNavigate("saved") },
                    )
                    ui.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    ProfileViewToggle(ui.selectedViewIsGrid, onToggleView,
                        title = stringResource(if (ui.isMe) R.string.my_events else R.string.user_events))
                }
            }
            if (ui.selectedViewIsGrid) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) { header() }
                    items(count = events.itemCount, key = events.itemKey { it.id }) { i ->
                        events[i]?.let { item -> EventGridCard(item.event, onOpenItem) }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) { ProfileEventStatus(events) }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item { header() }
                    items(count = events.itemCount, key = events.itemKey { it.id }) { i ->
                        events[i]?.let { item -> EventCard(item.event, onOpenItem, onSave = onSaveItem) }
                    }
                    item { ProfileEventStatus(events) }
                }
            }
        }
    }
}

/** Prezentuje wynik lub błąd stronicowania wydarzeń w profilu. */
@Composable
private fun ProfileEventStatus(events: LazyPagingItems<FeedItemUi>) {
    val refresh = events.loadState.refresh
    when (val load = if (refresh is LoadState.NotLoading) events.loadState.append else refresh) {
        LoadState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
        is LoadState.Error -> Column(Modifier.padding(16.dp)) {
            Text(load.error.toUserMessage(), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = events::retry) { Text(stringResource(R.string.form_retry_9f5cd8)) }
        }
        is LoadState.NotLoading -> if (events.itemCount == 0 && load.endOfPaginationReached) {
            Text(stringResource(R.string.form_no_events_yet_81ab95), Modifier.padding(16.dp))
        }
    }
}
