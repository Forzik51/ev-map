package feature.explore

import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.evmap.mobileapp.core.data.dto.EventCategoryDto
import com.evmap.mobileapp.feature.explore.ui.ExploreViewModel
import core.navigation.FeatureEntry
import core.ui.model.EventUi
import core.ui.model.ProfileUserUi
import feature.explore.ui.ExploreScreen
import feature.saved.SavedFeature
import java.util.Base64

/** Rejestruje trasy Androida dla wyszukiwania osób i wydarzeń i wiąże je z ekranami. */
object ExploreFeature : FeatureEntry {
    override val route = "explore"
    internal const val QUERY_ARGUMENT = "query"

    /** Buduje trasę wyszukiwania użytkowników na potrzeby odnalezienia rozmówcy. */
    fun peopleRoute() = "$route?tab=users"

    /**
     * Buduje trasę wyszukiwania z zakodowanym tekstem zapytania.
     *
     * @param query tekst wyszukiwania.
     * @param categoryId identyfikator wybranej kategorii, jeśli podano.
     */
    fun routeForQuery(query: String, categoryId: Long? = null, openFilters: Boolean = false): String {
        if (query.isBlank() && categoryId == null && !openFilters) return route
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(query.encodeToByteArray())
        return "$route?$QUERY_ARGUMENT=$encoded" +
            (categoryId?.let { "&category=$it" } ?: "") + (if (openFilters) "&filters=true" else "")
    }

    /** Odtwarza zapytanie zakodowane w parametrze trasy. */
    internal fun decodeQuery(argument: String?): String =
        argument?.let { runCatching { Base64.getUrlDecoder().decode(it).decodeToString() }.getOrNull() }.orEmpty()

    /**
     * Dodaje miejsca docelowe modułu do przekazanego grafu nawigacji.
     *
     * @param onNavigateToRoute akcja otwarcia trasy przekazanej przez moduł.
     * @param onNavigateUp akcja powrotu w grafie nawigacji.
     */
    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        onNavigateToRoute: (String) -> Unit,
        onNavigateUp: () -> Unit
    ) {
        navGraphBuilder.composable(
            route = "$route?$QUERY_ARGUMENT={$QUERY_ARGUMENT}&category={category}&filters={filters}&tab={tab}",
            arguments = listOf(navArgument(QUERY_ARGUMENT) {
                type = NavType.StringType
                defaultValue = ""
            }, navArgument("category") { type = NavType.StringType; defaultValue = "" },
                navArgument("filters") { type = NavType.BoolType; defaultValue = false },
                navArgument("tab") { type = NavType.StringType; defaultValue = "" }),
        ) {
            val viewModel: ExploreViewModel = hiltViewModel()
            val uiState by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                viewModel.loadCategories()
            }

            ExploreScreen(
                uiState = uiState,
                onQueryChange = viewModel::updateQuery,
                onSearch = viewModel::submitSearch,
                onSelectTab = viewModel::selectTab,
                onUserClick = { userId ->
                    onNavigateToRoute("profile/$userId")
                },
                onEventClick = { eventId ->
                    onNavigateToRoute("events/$eventId")
                },
                onSaveEvent = { onNavigateToRoute(SavedFeature.pickerRoute(it)) },
                onOpenFilters = viewModel::openFilters,
                onCloseFilters = viewModel::closeFilters,
                onApplyFilters = viewModel::applyFilters,
                onBack = onNavigateUp,
                onSortChange = viewModel::updateSort,
                onCategoryChange = viewModel::updateCategory,
                onTagsChange = viewModel::updateTags,
                onRetryCategories = viewModel::loadCategories,
            )
        }
    }
}

/**
 * Stan wyszukiwania osób i wydarzeń, filtrów, historii zapytań i wyników.
 *
 * @property query tekst wyszukiwania.
 */
data class ExploreUiState(
    val query: String = "",
    val selectedTab: ExploreTab = ExploreTab.EVENTS,
    val users: List<ProfileUserUi> = emptyList(),
    val events: List<EventUi> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val filters: ExploreFilters = ExploreFilters(),
    val draftFilters: ExploreFilters? = null,
    val categories: List<EventCategoryDto>? = null,
    val loadingCategories: Boolean = false,
    val categoryLoadFailed: Boolean = false,
    val recentQueries: List<String> = emptyList(),
)

/**
 * Wybrane kryteria wyszukiwania wydarzeń, w tym kolejność, kategoria i tagi.
 *
 * @property categoryId identyfikator wybranej kategorii, jeśli podano.
 */
data class ExploreFilters(
    val sort: ExploreSort = ExploreSort.RELEVANCE,
    val categoryId: Long? = null,
    val tagsText: String = "",
)

/** Zakładki określające rodzaj wyników wyszukiwania. */
enum class ExploreTab(val apiValue: String) {
    /** Wskazuje zakładkę wyników zawierającą użytkowników. */
    USERS("users"),
    /** Wskazuje zakładkę wyników zawierającą wydarzenia. */
    EVENTS("events")
}

/** Tryby sortowania dostępne w wynikach wyszukiwania wydarzeń. */
enum class ExploreSort(val apiValue: String, val label: String) {
    /** Porządkuje wyniki według trafności zapytania. */
    RELEVANCE("relevance", "Relevance"),
    /** Porządkuje wydarzenia według daty. */
    DATE("date", "Date"),
    /** Porządkuje wydarzenia według oceny. */
    RATING("rating", "Rating"),
}
