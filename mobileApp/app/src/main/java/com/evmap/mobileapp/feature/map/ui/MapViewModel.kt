package com.evmap.mobileapp.feature.map.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evmap.mobileapp.core.data.dto.MapClusterDto
import com.evmap.mobileapp.core.data.remote.toUserMessage
import com.evmap.mobileapp.feature.map.data.DeviceLocation
import com.evmap.mobileapp.feature.map.data.MapRepository
import com.evmap.mobileapp.feature.map.data.toEventUi
import com.evmap.mobileapp.feature.map.data.toMapPinUi
import core.ui.model.EventUi
import core.ui.model.MapCameraUi
import core.ui.model.MapPinUi
import core.ui.model.MapViewport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

internal val initialMapCamera = MapCameraUi(52.2297, 21.0122, 11f)

/** Polecenia zmiany pozycji, zbliżenia lub kadru mapy. */
sealed interface MapCameraCommand {
    /** Polecenie ustawienia kamery na podanej pozycji i poziomie zbliżenia. */
    data class Center(val camera: MapCameraUi) : MapCameraCommand
    /** Polecenie zmiany zbliżenia kamery o podaną wartość. */
    data class Zoom(val delta: Double) : MapCameraCommand
    /** Polecenie dopasowania kadru do współrzędnych wskazanych znaczników. */
    data class Fit(val pins: List<MapPinUi>) : MapCameraCommand
}

/**
 * Stan mapy i wyników przestrzennych obejmujący filtry, znaczniki, klastry i podgląd.
 *
 * @property query tekst wyszukiwania.
 * @property categoryId identyfikator wybranej kategorii, jeśli podano.
 */
data class MapUiState(
    val query: String = "",
    val categoryId: Long? = null,
    val tagsText: String = "",
    val categories: List<com.evmap.mobileapp.core.data.dto.EventCategoryDto> = emptyList(),
    val pins: List<MapPinUi> = emptyList(),
    val clusters: List<MapClusterDto> = emptyList(),
    val location: DeviceLocation? = null,
    val selected: EventUi? = null,
    val selectedPin: MapPinUi? = null,
    val pinChoices: List<MapPinUi> = emptyList(),
    val detailsLoading: Boolean = false,
    val detailsError: String? = null,
    val loading: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
)

/** Koordynuje kamerę, wyszukiwanie, dane widocznego obszaru i wybór wydarzeń na mapie. */
@HiltViewModel
class MapViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val repository: MapRepository,
    private val events: com.evmap.mobileapp.feature.events.data.EventsRepository? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(MapUiState())
    val state = _state.asStateFlow()

    private var camera = MapCameraUi(
        lat = savedState.get<Double>("mapLatitude") ?: initialMapCamera.lat,
        lng = savedState.get<Double>("mapLongitude") ?: initialMapCamera.lng,
        zoom = savedState.get<Float>("mapZoom") ?: initialMapCamera.zoom,
    )
    /** Zwraca ostatnią zapamiętaną pozycję kamery. */
    fun cameraPosition(): MapCameraUi = camera

    private var viewport: MapViewport? = null
    private var loadJob: Job? = null
    private var detailsJob: Job? = null
    private val cameraCommands = Channel<MapCameraCommand>(Channel.BUFFERED)
    val commands = cameraCommands.receiveAsFlow()

    /**
     * Zapisuje pozycję i granice widoku, po czym aktualizuje dane mapy po faktycznej zmianie obszaru.
     *
     * @param visible obszar mapy widoczny po zakończeniu ruchu kamery.
     */
    fun cameraStopped(position: MapCameraUi, visible: MapViewport) {
        camera = position
        savedState["mapLatitude"] = position.lat
        savedState["mapLongitude"] = position.lng
        savedState["mapZoom"] = position.zoom
        if (viewport == visible) return
        val changedMode = viewport?.showClusters != visible.showClusters
        viewport = visible
        if (state.value.query.isBlank()) {
            if (changedMode) _state.update { it.copy(pins = emptyList(), clusters = emptyList()) }
            loadViewport()
        }
    }

    init { viewModelScope.launch { events?.getCategories()?.onSuccess { items->_state.update { it.copy(categories=items) } } } }
    /**
     * Zatwierdza kryteria wyszukiwania i inicjuje pobranie nowych wyników.
     *
     * @param categoryId identyfikator wybranej kategorii, jeśli podano.
     * @param tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
     */
    fun applyFilters(categoryId: Long?, tags: String) { _state.update { it.copy(categoryId=categoryId,tagsText=tags) };retry() }
    /** Rozdziela wpisaną listę tagów, usuwa odstępy na brzegach i pomija puste wartości. */
    private fun filterTags()=state.value.tagsText.split(',').map(String::trim).filter(String::isNotEmpty)
    /** Aktualizuje tekst i anuluje starsze pobranie. Dla pustej frazy przywraca dane widocznego obszaru. */
    fun updateQuery(value: String) {
        val query = value.trim()
        val changed = query != state.value.query.trim()
        _state.update { it.copy(query = value) }
        if (!changed) return
        dismissPreview()
        loadJob?.cancel()
        _state.update {
            it.copy(pins = emptyList(), clusters = emptyList(), loading = false, loaded = false, error = null)
        }
        when {
            query.isEmpty() -> loadViewport()
            query.length >= 2 -> search(query, debounce = true)
        }
    }

    /** Ponawia bieżące wyszukiwanie tekstowe albo pobiera dane widocznego obszaru. */
    fun retry() {
        val query = state.value.query.trim()
        if (query.isEmpty()) loadViewport()
        else if (query.length >= 2) search(query, debounce = false)
    }

    /** Pobiera znaczniki lub klastry dla aktualnych granic i poziomu zbliżenia. */
    private fun loadViewport() {
        val visible = viewport ?: return
        loadJob?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        loadJob = viewModelScope.launch {
            if (visible.showClusters) {
                val result = repository.clusters(visible,state.value.categoryId?.let(::listOf),filterTags())
                ensureActive()
                result.onSuccess { clusters ->
                    _state.update { it.copy(clusters = clusters, pins = emptyList(), loading = false, loaded = true) }
                }.onFailure(::showLoadError)
            } else {
                val result = repository.bounds(visible,state.value.categoryId?.let(::listOf),filterTags())
                ensureActive()
                result.onSuccess { items ->
                    _state.update { it.copy(pins = items.map { item -> item.toMapPinUi() }, clusters = emptyList(), loading = false, loaded = true) }
                }.onFailure(::showLoadError)
            }
        }
    }

    /**
     * Uruchamia przeszukiwanie mapy, opcjonalnie odracza żądanie i dopasowuje kadr do zwróconych znaczników.
     *
     * @param query tekst wyszukiwania.
     */
    private fun search(query: String, debounce: Boolean) {
        loadJob?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        loadJob = viewModelScope.launch {
            if (debounce) delay(300)
            val result = repository.search(query, camera.lat, camera.lng,state.value.categoryId?.let(::listOf),filterTags())
            ensureActive()
            result.onSuccess { items ->
                val pins = items.map { it.toMapPinUi() }
                _state.update { it.copy(pins = pins, clusters = emptyList(), loading = false, loaded = true) }
                if (pins.isNotEmpty()) cameraCommands.trySend(MapCameraCommand.Fit(pins))
            }.onFailure(::showLoadError)
        }
    }

    /** Umieszcza komunikat o nieudanym pobraniu danych w stanie ekranu. */
    private fun showLoadError(error: Throwable) {
        _state.update { it.copy(loading = false, error = error.toUserMessage()) }
    }

    /** Rozpoznaje trafione znaczniki i otwiera podgląd albo listę wydarzeń w tym samym punkcie. */
    fun selectPins(ids: Set<String>) {
        val pins = state.value.pins
        val touched = pins.filter { it.id in ids }
        val points = touched.mapTo(hashSetOf()) { it.lat to it.lng }
        val matches = pins.filter { (it.lat to it.lng) in points }
        if (matches.size == 1) selectPin(matches.single())
        else if (matches.isNotEmpty()) {
            dismissPreview()
            _state.update { it.copy(pinChoices = matches) }
        }
    }

    /** Ustawia znacznik i pobiera szczegóły potrzebne do podglądu wydarzenia. */
    fun selectPin(pin: MapPinUi) {
        val eventId = pin.id.toLongOrNull() ?: return
        detailsJob?.cancel()
        _state.update {
            it.copy(selectedPin = pin, pinChoices = emptyList(), selected = null, detailsLoading = true, detailsError = null)
        }
        detailsJob = viewModelScope.launch {
            val result = repository.details(eventId)
            ensureActive()
            result.onSuccess { details ->
                _state.update { it.copy(selected = details.toEventUi(), detailsLoading = false) }
            }.onFailure { error ->
                _state.update { it.copy(detailsLoading = false, detailsError = error.toUserMessage()) }
            }
        }
    }

    /** Zamyka podgląd i czyści wybór znaczników oraz stan pobierania szczegółów. */
    fun dismissPreview() {
        detailsJob?.cancel()
        _state.update {
            it.copy(selected = null, selectedPin = null, pinChoices = emptyList(), detailsLoading = false, detailsError = null)
        }
    }

    /** Przekazuje polecenie zmiany zbliżenia kamery. */
    fun zoom(delta: Double) { cameraCommands.trySend(MapCameraCommand.Zoom(delta)) }

    /** Przywraca domyślny kadr mapy i zamyka podgląd. */
    fun recenter() { cameraCommands.trySend(MapCameraCommand.Center(initialMapCamera)) }

    /**
     * Zmienia kadr mapy, aby przybliżyć wskazane skupisko wydarzeń.
     *
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     */
    fun selectCluster(lat: Double, lng: Double) {
        cameraCommands.trySend(MapCameraCommand.Center(MapCameraUi(lat, lng, (camera.zoom + 2f).coerceAtMost(22f))))
    }

    /** Ustawia znacznik pozycji urządzenia i przesuwa kamerę do jego współrzędnych. */
    fun showLocation(location: DeviceLocation) {
        _state.update { it.copy(location = location) }
        val zoom = if (location.precise) 15f else 12f
        cameraCommands.trySend(MapCameraCommand.Center(MapCameraUi(location.lat, location.lng, zoom)))
    }

    /** Usuwa znacznik pozycji urządzenia ze stanu mapy. */
    fun clearLocation() { _state.update { it.copy(location = null) } }
}
