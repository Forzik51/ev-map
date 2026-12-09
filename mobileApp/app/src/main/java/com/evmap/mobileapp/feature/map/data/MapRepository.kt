package com.evmap.mobileapp.feature.map.data

import com.evmap.mobileapp.core.data.remote.MapApi
import core.ui.model.MapViewport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

/** Łączy klienta z API w zakresie danych przestrzennych wydarzeń. */
@Singleton
class MapRepository @Inject constructor(
    private val mapApi: MapApi,
) {
    /**
     * Pobiera wydarzenia przecinające widoczny obszar. W razie przekroczenia południka 180° scala wyniki i usuwa
     * powtórzone identyfikatory.
     *
     * @param viewport granice widocznego obszaru mapy.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    suspend fun bounds(viewport: MapViewport, categoryIds: List<Long>?=null, tags: List<String>?=null) = request {
        acrossBounds(viewport) { bounds ->
            mapApi.bounds(bounds.south, bounds.west, bounds.north, bounds.east, DEFAULT_LIMIT, categoryIds, tags)
        }.distinctBy { it.eventId }
    }

    /**
     * Pobiera zagregowane punkty i liczebności wydarzeń w obszarze mapy.
     *
     * @param viewport granice widocznego obszaru mapy.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    suspend fun clusters(viewport: MapViewport, categoryIds: List<Long>?=null, tags: List<String>?=null) = request {
        acrossBounds(viewport) { bounds ->
            mapApi.clusters(bounds.south, bounds.west, bounds.north, bounds.east, bounds.zoom, categoryIds, tags)
        }
    }

    /**
     * Odczytuje dane wskazanego zasobu mapy.
     *
     * @param eventId identyfikator wydarzenia.
     */
    suspend fun details(eventId: Long) = request { mapApi.details(eventId) }

    /**
     * Wyszukuje dane mapy pasujące do zapytania.
     *
     * @param query tekst wyszukiwania.
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     * @param categoryIds identyfikatory kategorii używane do filtrowania.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    suspend fun search(query: String, lat: Double, lng: Double, categoryIds: List<Long>?=null, tags: List<String>?=null) = request {
        mapApi.search(query = query, lat = lat, lng = lng, limit = DEFAULT_LIMIT, categoryIds=categoryIds, tags=tags)
    }

    /**
     * Pobiera i scala dane obu części widocznego obszaru, gdy przecina on południk 180°.
     *
     * @param viewport granice widocznego obszaru mapy.
     */
    private suspend fun <T> acrossBounds(viewport: MapViewport, load: suspend (MapViewport) -> List<T>): List<T> =
        coroutineScope { viewport.apiBounds().map { bounds -> async { load(bounds) } }.awaitAll().flatten() }

    /** Wykonuje wywołanie i opakowuje jego wynik do dalszej obsługi. */
    private suspend fun <T> request(load: suspend () -> T): Result<T> = try {
        Result.success(load())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }

    /** Przechowuje deklaracje powiązane z typem [MapRepository]. */
    private companion object {
        const val DEFAULT_LIMIT = 50
    }
}
