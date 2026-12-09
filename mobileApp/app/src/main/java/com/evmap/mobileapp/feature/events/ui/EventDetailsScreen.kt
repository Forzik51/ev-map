package com.evmap.mobileapp.feature.events.ui

import core.ui.components.AppTextField
import core.ui.components.AppButton
import androidx.compose.ui.res.stringResource
import com.evmap.mobileapp.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.evmap.mobileapp.core.data.dto.EventCommentDto
import com.evmap.mobileapp.feature.feed.data.toAbsoluteMediaUrl
import com.evmap.mobileapp.feature.feed.data.toEventUi
import feature.events.ui.components.EventCover
import core.ui.components.AppIcon
import core.ui.components.AppSymbol
import core.ui.components.CategoryChip
import androidx.compose.material3.Surface
import core.designsystem.Spacing
import core.ui.components.AppBottomBar
import core.ui.components.ChipsFlowRow
import feature.events.ui.components.MediaHeader
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Wyświetla szczegóły wydarzenia, zdjęcia, oceny, komentarze i akcje zależne od uprawnień.
 *
 * @param onBack akcja powrotu do poprzedniego ekranu.
 * @param onSave akcja zapisu wybranej pozycji lub bieżącego formularza.
 * @param onNavigate akcja przejścia do wskazanej trasy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
    onReport: () -> Unit,
    onSave: () -> Unit,
    onNavigate: (String) -> Unit,
    refreshAfterEdit: Boolean,
    onRefreshConsumed: () -> Unit,
    viewModel: EventViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val event = state.event
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = state.deleting) { }

    LaunchedEffect(Unit) {
        if (!refreshAfterEdit) viewModel.load()
    }
    LaunchedEffect(refreshAfterEdit) {
        if (refreshAfterEdit) {
            viewModel.load()
            onRefreshConsumed()
        }
    }
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ui_event_details_bc2a9), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !state.deleting) {
                        AppIcon(AppSymbol.Back, stringResource(R.string.form_back_b52b36))
                    }
                },
                actions = {
                    if (event != null) {
                        IconButton(onClick = onSave, enabled = !state.deleting) {
                            AppIcon(AppSymbol.Bookmark, stringResource(R.string.form_save_event_cf926c))
                        }
                        IconButton(onClick = viewModel::share, enabled = !state.sharing && !state.deleting) {
                            Icon(Icons.Default.Share, contentDescription = if (event.myShared) "Undo repost" else "Repost",
                                tint = if (event.myShared) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = onReport, enabled = !state.deleting) {
                            Icon(Icons.Default.Report, contentDescription = stringResource(R.string.form_report_event_4b44fc))
                        }
                        if (state.canManage) {
                            Box {
                                IconButton(onClick = { menuOpen = true }, enabled = !state.deleting) {
                                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.form_manage_event_529a43))
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(text = { Text(stringResource(R.string.form_edit_event_a70284)) }, onClick = {
                                        menuOpen = false
                                        onEdit()
                                    })
                                    DropdownMenuItem(text = { Text(stringResource(R.string.form_delete_event_cb30da)) }, onClick = {
                                        menuOpen = false
                                        confirmDelete = true
                                    })
                                }
                            }
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!state.deleting) AppBottomBar(currentRoute = null, onNavigate = onNavigate)
        },
    ) { padding ->
        if (event == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (state.loading) CircularProgressIndicator()
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::load) { Text(stringResource(R.string.form_retry_9f5cd8)) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
            ) {
                val media = state.photos.mapNotNull { it.imagePath.toAbsoluteMediaUrl() }
                    .ifEmpty { listOfNotNull(event.imagePath.toAbsoluteMediaUrl()) }
                item { EventCover(event.toEventUi().copy(imageUrl = media.firstOrNull())) }
                if (media.size > 1) item { MediaHeader(media = media.drop(1)) }
                state.photosError?.let { error ->
                    item {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::loadPhotos) { Text(stringResource(R.string.form_retry_photos_e6eaff)) }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        Text(event.name, style = MaterialTheme.typography.headlineLarge)
                        event.locationName?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
                        Text(com.evmap.mobileapp.core.ui.formatEventSchedule(event.startsAt,event.dateMode,event.startsOn,event.endsOn,event.timeZone))
                        event.endsAt?.takeIf {event.dateMode=="DATETIME"}?.let { Text("Ends ${it.displayDateTime()}") }
                        Text(event.description)
                        if(event.tags.isNotEmpty()) Text(event.tags.joinToString(" · ") { "#$it" })
                        if (event.categories.isNotEmpty()) {
                            ChipsFlowRow {
                                event.categories.forEach { category ->
                                    CategoryChip(category.name, true, {})
                                }
                            }
                        }
                        Text("${event.repostsCount} reposts", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { onNavigate("profile/${event.userId}") }) {
                            AppIcon(AppSymbol.Profile)
                            Text(stringResource(R.string.ui_view_organiser_profile_a73b0), Modifier.padding(start = Spacing.s))
                        }
                    }
                }
                item {
                    RatingSection(
                        average = event.ratingAvg,
                        count = event.ratingsCount,
                        selected = event.myRating,
                        enabled = !state.savingRating && !state.deleting,
                        onRate = viewModel::rate,
                    )
                    if (state.savingRating) Text(stringResource(R.string.form_saving_rating_1cd1af))
                    if (state.deleting) Text(stringResource(R.string.form_deleting_event_49befd))
                    state.actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    state.loadError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::load) { Text(stringResource(R.string.form_refresh_event_d0a191)) }
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Comments (${event.commentsCount})", style = MaterialTheme.typography.titleMedium)
                    AppTextField(
                        value = state.commentText,
                        onValueChange = viewModel::updateComment,
                        label = { Text(stringResource(R.string.form_write_a_comment_9ea900)) },
                        supportingText = { Text("${state.commentText.codePointCount(0, state.commentText.length)}/100") },
                        enabled = !state.sendingComment && !state.deleting,
                        isError = state.commentError != null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    state.commentError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    AppButton(
                        onClick = viewModel::sendComment,
                        enabled = state.commentText.isNotBlank() && !state.sendingComment && !state.deleting,
                    ) { Text(if (state.sendingComment) "Sending…" else "Post comment") }
                }
                items(state.comments, key = { it.id }) { comment -> CommentRow(comment) }
                item {
                    when {
                        state.loadingComments -> CircularProgressIndicator()
                        state.commentsError != null -> {
                            Text(state.commentsError.orEmpty(), color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = { viewModel.loadComments() }) { Text(stringResource(R.string.form_retry_comments_216627)) }
                        }
                        state.comments.isEmpty() -> Text(stringResource(R.string.form_no_comments_yet_d14da3))
                        state.nextCommentPage != null -> TextButton(onClick = { viewModel.loadComments() }) {
                            Text(stringResource(R.string.form_load_more_comments_fcf82c))
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete && event != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.form_delete_event_ce712d)) },
            text = { Text("Delete ${event.name} and its photos and comments?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete()
                }) { Text(stringResource(R.string.form_delete_f6fdbe)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.form_cancel_77dfd2)) } },
        )
    }
}

/** Prezentuje ocenę wydarzenia i pozwala przekazać zmianę oceny użytkownika. */
@Composable
private fun RatingSection(average: Double?, count: Int, selected: Double?, enabled: Boolean, onRate: (Int) -> Unit) {
    Text(
        average?.let { "Rating ${it.displayRating()} / 5 · $count ratings" } ?: "No ratings yet",
        style = MaterialTheme.typography.titleMedium,
    )
    Text(selected?.let { "Your rating ${it.displayRating()} / 5" } ?: "Rate this event")
    Row {
        (1..5).forEach { rating ->
            val filled = selected != null && rating <= selected
            IconButton(onClick = { onRate(rating) }, enabled = enabled) {
                Icon(
                    if (filled) Icons.Default.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Rate $rating out of 5",
                    tint = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Przedstawia autora, treść i datę komentarza do wydarzenia. */
@Composable
private fun CommentRow(comment: EventCommentDto) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
    Column(Modifier.fillMaxWidth().padding(Spacing.m), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(comment.username ?: "User", style = MaterialTheme.typography.labelLarge)
        Text(comment.commentAt.displayDateTime(), style = MaterialTheme.typography.bodySmall)
        Text(comment.text)
    }
    }
}

/** Formatuje znacznik czasu rozpoczęcia wydarzenia do wyświetlenia. */
internal fun String?.displayDateTime(): String = runCatching {
    Instant.parse(this).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(java.util.Locale.ENGLISH))
}.getOrDefault(this ?: "Date to be announced")
