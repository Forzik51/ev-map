package feature.feed

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.evmap.mobileapp.feature.feed.ui.FeedRoute
import core.navigation.FeatureEntry
import feature.events.EventsFeature
import feature.explore.ExploreFeature
import feature.saved.SavedFeature

/** Rejestruje trasy Androida dla strumienia wydarzeń i wiąże je z ekranami. */
object FeedFeature : FeatureEntry {
    override val route = "feed"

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
        navGraphBuilder.composable(route) {
            FeedRoute(
                currentRoute = route,
                onOpenItem = { eventId -> onNavigateToRoute("events/$eventId") },
                onSaveItem = { onNavigateToRoute(SavedFeature.pickerRoute(it)) },
                onOpenSearch = { query -> onNavigateToRoute(ExploreFeature.routeForQuery(query)) },
                onOpenCatalog = { onNavigateToRoute(EventsFeature.List) },
                onNavigate = onNavigateToRoute
                , onOpenFilters = { onNavigateToRoute(ExploreFeature.routeForQuery("", openFilters = true)) },
                onOpenCategory = { id -> onNavigateToRoute(ExploreFeature.routeForQuery("", id, true)) },
            )
        }
    }
}
