package com.evmap.mobileapp.feature.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.evmap.mobileapp.core.data.dto.MapClusterDto
import com.evmap.mobileapp.core.data.dto.MapEventItemDto
import com.evmap.mobileapp.core.data.dto.MapPointDto
import com.evmap.mobileapp.core.data.remote.MapApi
import com.evmap.mobileapp.feature.map.data.MapRepository
import com.evmap.mobileapp.feature.map.ui.MapViewModel
import core.ui.model.MapCameraUi
import core.ui.model.MapViewport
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Grupuje scenariusze testowe dotyczące danych przestrzennych wydarzeń. */
@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val api = FakeMapApi()
    private lateinit var model: MapViewModel

    /** Przygotowuje zależności i stan przed każdym testem danych przestrzennych wydarzeń. */
    @Before fun setup() {
        Dispatchers.setMain(dispatcher)
        model = MapViewModel(SavedStateHandle(), MapRepository(api))
    }

    /** Usuwa skutki testu i przywraca ustawienia użyte podczas przygotowania. */
    @After fun cleanup() {
        model.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    /** Sprawdza podział obszaru przy południku 180° i deduplikację identyfikatorów wyników. */
    @Test fun splitsDatelineBoundsAndDeduplicatesEventIds() = runTest(dispatcher) {
        val visible = MapViewport(10.0, 175.0, 20.0, -175.0, 12)
        model.cameraStopped(camera(12), visible)
        runCurrent()

        assertEquals(listOf(175.0 to 180.0, -180.0 to -175.0), api.bounds)
        assertEquals(listOf("1"), model.state.value.pins.map { it.id })
        assertEquals(visible.apiBounds(), visible.copy(east = 185.0).apiBounds())
        assertEquals(listOf(-180.0 to 180.0), visible.copy(west = -185.0, east = 185.0).apiBounds().map { it.west to it.east })
    }

    /** Sprawdza zmianę trybu po przekroczeniu progu zbliżenia i pominięcie starszej odpowiedzi. */
    @Test fun crossesZoomThresholdAndIgnoresOutdatedViewportResponse() = runTest(dispatcher) {
        val lateClusters = CompletableDeferred<List<MapClusterDto>>()
        api.loadClusters = { withContext(NonCancellable) { lateClusters.await() } }
        val visible = MapViewport(51.0, 20.0, 53.0, 22.0, 11)
        model.cameraStopped(camera(11), visible)
        runCurrent()
        assertEquals(listOf(11), api.clusterZooms)

        model.cameraStopped(camera(12), visible.copy(zoom = 12))
        runCurrent()
        assertEquals("1", model.state.value.pins.single().id)
        lateClusters.complete(listOf(MapClusterDto(20, MapPointDto(52.0, 21.0))))
        runCurrent()
        assertTrue(model.state.value.clusters.isEmpty())
        assertEquals("1", model.state.value.pins.single().id)
    }

    /** Sprawdza odroczenie wyszukiwania oraz powrót do danych widocznego obszaru po wyczyszczeniu zapytania. */
    @Test fun debouncesSearchAndClearingItLoadsVisibleBoundsAgain() = runTest(dispatcher) {
        val visible = MapViewport(51.0, 20.0, 53.0, 22.0, 12)
        model.cameraStopped(camera(12), visible)
        runCurrent()

        model.updateQuery("Mu")
        advanceTimeBy(150)
        model.updateQuery("Music")
        advanceTimeBy(299)
        assertTrue(api.searches.isEmpty())
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("Music"), api.searches)
        model.cameraStopped(camera(13), visible.copy(zoom = 13, south = 51.5))
        runCurrent()
        assertEquals(1, api.bounds.size)

        model.updateQuery("")
        runCurrent()
        assertEquals(2, api.bounds.size)
    }

    /**
     * Tworzy zadaną pozycję kamery do testowania zmiany obszaru mapy.
     *
     * @param zoom poziom zbliżenia mapy.
     */
    private fun camera(zoom: Int) = MapCameraUi(52.0, 21.0, zoom.toFloat())

    /** Kontrakt Retrofit określający żądania HTTP dla danych przestrzennych wydarzeń. */
    private class FakeMapApi : MapApi {
        val bounds = mutableListOf<Pair<Double, Double>>()
        val clusterZooms = mutableListOf<Int>()
        val searches = mutableListOf<String>()
        var loadClusters: suspend () -> List<MapClusterDto> = { emptyList() }

        /**
         * Pobiera wydarzenia z sąsiedztwa wyrażonego promieniem w metrach.
         *
         * @param lat szerokość geograficzna w stopniach.
         * @param lng długość geograficzna w stopniach.
         * @param radiusMeters promień wyszukiwania w metrach.
         * @param limit maksymalna liczba zwracanych elementów.
         * @param categoryIds identyfikatory kategorii używane do filtrowania.
         * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
         */
        override suspend fun nearby(lat: Double, lng: Double, radiusMeters: Double?, limit: Int?, categoryIds: List<Long>?, tags: List<String>?) = error("Unexpected nearby request")

        /**
         * Pobiera wydarzenia przecinające zadany obszar geograficzny.
         *
         * @param minLat południowa granica szerokości geograficznej w stopniach.
         * @param minLng zachodnia granica długości geograficznej w stopniach.
         * @param maxLat północna granica szerokości geograficznej w stopniach.
         * @param maxLng wschodnia granica długości geograficznej w stopniach.
         * @param limit maksymalna liczba zwracanych elementów.
         * @param categoryIds identyfikatory kategorii używane do filtrowania.
         * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
         */
        override suspend fun bounds(minLat: Double, minLng: Double, maxLat: Double, maxLng: Double, limit: Int?, categoryIds: List<Long>?, tags: List<String>?): List<MapEventItemDto> {
            bounds += minLng to maxLng
            return listOf(event("Viewport event"))
        }

        /**
         * Pobiera zagregowane punkty i liczebności wydarzeń w obszarze mapy.
         *
         * @param minLat południowa granica szerokości geograficznej w stopniach.
         * @param minLng zachodnia granica długości geograficznej w stopniach.
         * @param maxLat północna granica szerokości geograficznej w stopniach.
         * @param maxLng wschodnia granica długości geograficznej w stopniach.
         * @param zoom poziom zbliżenia mapy.
         * @param categoryIds identyfikatory kategorii używane do filtrowania.
         * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
         */
        override suspend fun clusters(minLat: Double, minLng: Double, maxLat: Double, maxLng: Double, zoom: Int, categoryIds: List<Long>?, tags: List<String>?): List<MapClusterDto> {
            clusterZooms += zoom
            return loadClusters()
        }

        /**
         * Odczytuje dane wskazanego zasobu mapy.
         *
         * @param eventId identyfikator wydarzenia.
         */
        override suspend fun details(eventId: Long) = error("Unexpected detail request")

        /**
         * Wyszukuje dane mapy pasujące do zapytania.
         *
         * @param query tekst wyszukiwania.
         * @param lat szerokość geograficzna w stopniach.
         * @param lng długość geograficzna w stopniach.
         * @param limit maksymalna liczba zwracanych elementów.
         * @param categoryIds identyfikatory kategorii używane do filtrowania.
         * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
         */
        override suspend fun search(query: String, lat: Double?, lng: Double?, limit: Int?, categoryIds: List<Long>?, tags: List<String>?): List<MapEventItemDto> {
            searches += query
            return listOf(event(query))
        }

        /** Buduje przykładową pozycję wydarzenia zwracaną przez zastępcze API mapy. */
        private fun event(name: String) = MapEventItemDto(
            1, name, null, "POINT", MapPointDto(52.0, 21.0), null, null, 0.0, 0, emptyList(),
        )
    }
}
