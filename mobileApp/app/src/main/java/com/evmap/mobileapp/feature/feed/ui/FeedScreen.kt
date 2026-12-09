package feature.feed.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.evmap.mobileapp.feature.feed.ui.FeedHeader
import core.designsystem.AppTheme
import core.designsystem.Spacing
import core.ui.components.AppBottomBar
import core.ui.model.EventUi
import core.ui.model.FeedItemUi
import feature.events.ui.components.EventCard


/** Renderuje przykładowy strumień na potrzeby podglądu Compose. */
@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun FeedScreenPreview() {
    val e1 = EventUi(
        id = "event1",
        title = "First",
        location = "Hello",
        startsAt = "000000",
        description = "Preview item",
        imageUrl = null,
        rating = 4.6,
        reviewCount = 120
    )
    val e2 = EventUi(
        id = "event2",
        title = "Second",
        location = "World",
        startsAt = "000000",
        description = "Preview item",
        imageUrl = null,
        rating = 4.8,
        reviewCount = 87
    )

    val sampleItems = listOf(
        FeedItemUi(id = "1", event = e1, timestamp = System.currentTimeMillis(), isPromoted = true),
        FeedItemUi(id = "2", event = e2)
    )

    AppTheme { FeedScreen(
        query = "",
        items = sampleItems,
        currentRoute = "feed",
        onQueryChange = {},
        onOpenItem = {},
        onOpenSearch = {},
        onOpenCreate = {},
        onNavigate = {},
        modifier = Modifier
    ) }
}



/**
 * Wyświetla strumień wydarzeń, wyszukiwanie i nawigację aplikacji.
 *
 * @param query tekst wyszukiwania.
 * @param onQueryChange akcja przekazująca nowy tekst wyszukiwania.
 * @param onNavigate akcja przejścia do wskazanej trasy.
 * @param modifier modyfikator przekazany do głównego elementu Compose.
 */
@Composable
fun FeedScreen(
    query: String,
    items: List<FeedItemUi>,
    currentRoute: String?,
    onQueryChange: (String) -> Unit,
    onOpenItem: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCreate: () -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<com.evmap.mobileapp.core.data.dto.EventCategoryDto> = emptyList(),
    onSaveItem: ((String) -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            AppBottomBar(
                currentRoute = currentRoute,
                onNavigate = onNavigate
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            FeedHeader(query, onQueryChange, categories, onOpenSearch, onOpenSearch,
                { onOpenSearch() }, { onNavigate("map") }, { onNavigate("events/list") })

            // Feed content
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.m)
            ) {
                items(
                    items = items,
                    key = { it.id }
                ) { feedItem ->
                    EventCard(
                        event = feedItem.event,
                        onClick = { onOpenItem(feedItem.event.id) },
                        onSave = onSaveItem,
                    )
                }
            }
        }
    }
}
