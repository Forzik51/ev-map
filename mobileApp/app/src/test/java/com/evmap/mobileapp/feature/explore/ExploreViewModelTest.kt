package com.evmap.mobileapp.feature.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.evmap.mobileapp.core.data.dto.EventCategoryDto
import com.evmap.mobileapp.core.data.dto.SearchEventDto
import com.evmap.mobileapp.core.data.dto.SearchResponseDto
import com.evmap.mobileapp.core.data.dto.SearchSuggestionDto
import com.evmap.mobileapp.core.data.remote.EventsApi
import com.evmap.mobileapp.core.data.remote.SearchApi
import com.evmap.mobileapp.feature.events.data.EventsRepository
import com.evmap.mobileapp.feature.explore.data.SearchRepository
import com.evmap.mobileapp.feature.explore.ui.ExploreViewModel
import feature.explore.ExploreFeature
import feature.explore.ExploreSort
import feature.explore.ExploreTab
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import java.io.IOException

/** Grupuje scenariusze testowe dotyczące wyszukiwania osób i wydarzeń. */
@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val api = FakeSearchApi()
    private var categoryAttempts = 0
    private var failCategories = false
    private lateinit var viewModel: ExploreViewModel

    /** Przygotowuje zależności i stan przed każdym testem wyszukiwania osób i wydarzeń. */
    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    /** Usuwa skutki testu i przywraca ustawienia użyte podczas przygotowania. */
    @After fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    /** Sprawdza zachowanie zapytania i zakładek oraz wysyłanie obsługiwanych parametrów filtrów. */
    @Test fun `navigation preserves query and tabs and filters send supported parameters`() = runTest(dispatcher) {
        val query = "музика & # %2F + ?"
        viewModel = createViewModel(query)
        runCurrent()
        assertEquals(query, viewModel.state.value.query)
        assertEquals(listOf(SearchRequest(query, "events", "relevance", null)), api.requests)

        viewModel.openFilters()
        runCurrent()
        assertEquals(listOf(EventCategoryDto(7, "Music")), viewModel.state.value.categories)
        viewModel.updateCategory(7)
        viewModel.updateSort(ExploreSort.DATE)
        viewModel.closeFilters()
        runCurrent()
        assertEquals(1, api.requests.size)

        viewModel.openFilters()
        assertEquals(ExploreSort.RELEVANCE, viewModel.state.value.draftFilters?.sort)
        assertNull(viewModel.state.value.draftFilters?.categoryId)
        viewModel.updateCategory(7)
        viewModel.updateSort(ExploreSort.RATING)
        viewModel.applyFilters()
        runCurrent()
        val filtered = SearchRequest(query, "events", "rating", listOf(7))
        assertEquals(filtered, api.requests.last())

        viewModel.selectTab(ExploreTab.USERS)
        runCurrent()
        assertEquals(SearchRequest(query, "users", null, null), api.requests.last())
        viewModel.selectTab(ExploreTab.EVENTS)
        runCurrent()
        assertEquals(filtered, api.requests.last())
        assertEquals(1, categoryAttempts)
    }

    /** Sprawdza odroczenie wyszukiwania i ignorowanie spóźnionych odpowiedzi. */
    @Test fun `typing debounces and an old response cannot replace the latest results`() = runTest(dispatcher) {
        val oldResponse = CompletableDeferred<SearchResponseDto>()
        api.respond = { query ->
            if (query == "Old") withContext(NonCancellable) { oldResponse.await() } else eventResult(query)
        }
        viewModel = createViewModel()
        runCurrent()
        assertTrue(api.requests.isEmpty())
        viewModel.updateQuery("O")
        advanceTimeBy(100)
        viewModel.updateQuery("Old")
        advanceTimeBy(249)
        runCurrent()
        assertTrue(api.requests.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("Old"), api.requests.map { it.query })

        viewModel.updateQuery("  Latest  ")
        viewModel.submitSearch()
        runCurrent()
        assertEquals(listOf("Old", "Latest"), api.requests.map { it.query })
        oldResponse.complete(eventResult("Old"))
        runCurrent()
        assertEquals("Latest", viewModel.state.value.events.single().title)
        assertFalse(viewModel.state.value.loading)
        assertNull(viewModel.state.value.error)
    }

    /** Sprawdza możliwość ponowienia początkowego wyszukiwania osób i pobrania kategorii. */
    @Test fun `initial username search and category loading can be retried after failure`() = runTest(dispatcher) {
        api.respond = { throw IOException("Offline") }
        viewModel = createViewModel("@alice")
        runCurrent()
        assertEquals(SearchRequest("@alice", "users", null, null), api.requests.single())
        assertEquals("Check your connection and try again.", viewModel.state.value.error)
        api.respond = { SearchResponseDto(type = "users", limit = 30) }
        viewModel.submitSearch()
        runCurrent()
        assertEquals(api.requests.first(), api.requests.last())
        assertNull(viewModel.state.value.error)

        failCategories = true
        viewModel.selectTab(ExploreTab.EVENTS)
        viewModel.openFilters()
        runCurrent()
        assertTrue(viewModel.state.value.categoryLoadFailed)
        failCategories = false
        viewModel.loadCategories()
        runCurrent()
        assertFalse(viewModel.state.value.categoryLoadFailed)
        assertEquals(7L, viewModel.state.value.categories?.single()?.id)
    }

    /** Sprawdza otwarcie panelu filtrów z kategorią wskazaną w odnośniku. */
    @Test fun `category link opens the filter sheet with its selection`() = runTest(dispatcher) {
        viewModel = createViewModel(arguments = mapOf("category" to "7", "filters" to true))
        runCurrent()
        assertEquals(7L, viewModel.state.value.filters.categoryId)
        assertEquals(7L, viewModel.state.value.draftFilters?.categoryId)
        assertTrue(api.requests.isEmpty())
    }

    /** Sprawdza otwarcie wyszukiwania osób dla nowej wiadomości bez żądania z pustym zapytaniem. */
    @Test fun `new message opens people search without submitting an empty query`() = runTest(dispatcher) {
        viewModel = createViewModel(arguments = mapOf("tab" to "users"))
        runCurrent()
        assertEquals(ExploreTab.USERS, viewModel.state.value.selectedTab)
        assertTrue(api.requests.isEmpty())
    }

    /** Sprawdza zapis wyłącznie zatwierdzonych zapytań i deduplikację bez uwzględniania wielkości liter. */
    @Test fun `recent queries contain only submitted searches and deduplicate case insensitively`() = runTest(dispatcher) {
        viewModel = createViewModel()
        viewModel.updateQuery("partial")
        advanceTimeBy(300)
        runCurrent()
        assertTrue(viewModel.state.value.recentQueries.isEmpty())
        for (query in listOf("Music", "Art", "Walks", "Meetups", "Food", "music")) {
            viewModel.updateQuery(query)
            viewModel.submitSearch()
            runCurrent()
        }
        assertEquals(listOf("music", "Food", "Meetups", "Walks", "Art"), viewModel.state.value.recentQueries)
    }

    /**
     * Tworzy model widoku z wstrzykniętymi zależnościami testowymi.
     *
     * @param query tekst wyszukiwania.
     */
    private fun createViewModel(query: String = "", arguments: Map<String, Any?> = emptyMap()): ExploreViewModel {
        val encoded = ExploreFeature.routeForQuery(query).substringAfter('=', "")
        val unusedApi = Retrofit.Builder().baseUrl("http://localhost/").build().create(EventsApi::class.java)
        val eventsApi = object : EventsApi by unusedApi {
            /** Pobiera kategorie używane przy obsłudze wyszukiwania osób i wydarzeń. */
            override suspend fun getCategories(): List<EventCategoryDto> {
                categoryAttempts++
                if (failCategories) throw IOException("Offline")
                return listOf(EventCategoryDto(7, "Music"))
            }
        }
        return ExploreViewModel(
            SearchRepository(api),
            EventsRepository(eventsApi),
            SavedStateHandle(mapOf(ExploreFeature.QUERY_ARGUMENT to encoded) + arguments),
        )
    }

    /** Buduje przykładową odpowiedź zawierającą wydarzenie do testu. */
    private fun eventResult(name: String) = SearchResponseDto(
        type = "events",
        limit = 30,
        events = listOf(SearchEventDto(1, name, "Description", null, "2030-03-22T18:30:00Z", 0.0, 0, null, emptyList())),
    )

    /**
     * Migawka parametrów żądania przechwyconego przez testowe API wyszukiwania.
     *
     * @property query tekst wyszukiwania.
     */
    private data class SearchRequest(val query: String, val type: String?, val sort: String?, val categories: List<Long>?)

    /** Kontrakt Retrofit określający żądania HTTP dla wyszukiwania osób i wydarzeń. */
    private class FakeSearchApi : SearchApi {
        val requests = mutableListOf<SearchRequest>()
        var respond: suspend (String) -> SearchResponseDto = { SearchResponseDto(type = "events", limit = 30) }

        /**
         * Pobiera wyniki wyszukiwania osób i wydarzeń pasujące do zapytania i obsługiwanych filtrów.
         *
         * @param query tekst wyszukiwania.
         * @param lat szerokość geograficzna w stopniach.
         * @param lng długość geograficzna w stopniach.
         * @param limit maksymalna liczba zwracanych elementów.
         * @param categoryIds identyfikatory kategorii używane do filtrowania.
         * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
         */
        override suspend fun search(
            query: String, type: String?, lat: Double?, lng: Double?, limit: Int?, sort: String?, categoryIds: List<Long>?, tags: List<String>?,
        ): SearchResponseDto {
            requests += SearchRequest(query, type, sort, categoryIds)
            return respond(query)
        }

        /**
         * Pobiera propozycje uzupełnienia zapytania wyszukiwania.
         *
         * @param query tekst wyszukiwania.
         * @param limit maksymalna liczba zwracanych elementów.
         */
        override suspend fun suggestions(query: String, limit: Int?): List<SearchSuggestionDto> = emptyList()
        /**
         * Pobiera popularne frazy dostępne przed wpisaniem zapytania.
         *
         * @param limit maksymalna liczba zwracanych elementów.
         */
        override suspend fun popular(limit: Int?): List<SearchSuggestionDto> = emptyList()
    }
}
