package core.navigation

import androidx.navigation.NavGraphBuilder

/** Kontrakt modułu funkcjonalnego rejestrującego swoje miejsca docelowe nawigacji. */
interface FeatureEntry {
    val route: String
    
    /**
     * Dodaje miejsca docelowe modułu do przekazanego grafu nawigacji.
     *
     * @param onNavigateToRoute akcja otwarcia trasy przekazanej przez moduł.
     * @param onNavigateUp akcja powrotu w grafie nawigacji.
     */
    fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        onNavigateToRoute: (String) -> Unit,
        onNavigateUp: () -> Unit
    )
}
