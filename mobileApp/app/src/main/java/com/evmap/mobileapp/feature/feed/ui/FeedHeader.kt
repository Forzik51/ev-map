package com.evmap.mobileapp.feature.feed.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.evmap.mobileapp.R
import com.evmap.mobileapp.core.data.dto.EventCategoryDto
import core.designsystem.Spacing
import core.ui.components.*

/**
 * Wyświetla nagłówek strumienia z wejściem do wyszukiwania i katalogu.
 *
 * @param query tekst wyszukiwania.
 * @param onQueryChange akcja przekazująca nowy tekst wyszukiwania.
 */
@Composable
internal fun FeedHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    categories: List<EventCategoryDto>,
    onSearch: () -> Unit,
    onFilters: () -> Unit,
    onCategory: (Long) -> Unit,
    onMap: () -> Unit,
    onCatalog: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.m, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.discover_city), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.events_nearby), style = MaterialTheme.typography.headlineLarge)
        }
        TextButton(onClick = onMap) {
            AppIcon(AppSymbol.Pin, size = 16.dp)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.nav_map), style = MaterialTheme.typography.bodySmall)
            AppIcon(AppSymbol.Down, size = 16.dp)
        }
    }
    SearchField(query, onQueryChange, stringResource(R.string.events_search_hint), onSearch = onSearch,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.m), onFilters = onFilters)
    LazyRow(contentPadding = PaddingValues(horizontal = Spacing.m, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { CategoryChip(stringResource(R.string.all), true, {}) }
        items(categories, key = { it.id }) { CategoryChip(it.name, false, { onCategory(it.id) }) }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.m),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(R.string.worth_exploring), style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = onCatalog) {
            Text(stringResource(R.string.form_all_events_3e83af), style = MaterialTheme.typography.bodySmall)
        }
    }
}
