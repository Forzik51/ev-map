package core.ui.model

/**
 * Znacznik wydarzenia z punktem mapy i opcjonalną geometrią obszaru albo trasy.
 *
 * @property lat szerokość geograficzna w stopniach.
 * @property lng długość geograficzna w stopniach.
 */
data class MapPinUi(
    val id: String,
    val lat: Double,
    val lng: Double,
    val eventTitle: String? = null,
    val geometry: String? = null
)

/**
 * Pozycja środka i poziom zbliżenia kamery mapy.
 *
 * @property lat szerokość geograficzna w stopniach.
 * @property lng długość geograficzna w stopniach.
 * @property zoom poziom zbliżenia mapy.
 */
data class MapCameraUi(
    val lat: Double,
    val lng: Double,
    val zoom: Float
)

/**
 * Granice widocznego prostokąta mapy i poziom zbliżenia używany przy grupowaniu.
 *
 * @property zoom poziom zbliżenia mapy.
 */
data class MapViewport(
    val south: Double,
    val west: Double,
    val north: Double,
    val east: Double,
    val zoom: Int,
) {
    /** Dzieli obszar przecinający południk 180° na granice akceptowane przez API. */
    fun apiBounds(): List<MapViewport> {
        val width = east - west
        if (kotlin.math.abs(width) >= 360.0) return listOf(copy(west = -180.0, east = 180.0))
        if (west in -180.0..180.0 && east in west..180.0) return listOf(this)

        val start = ((west + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        val end = start + (width % 360.0 + 360.0) % 360.0
        return if (end <= 180.0) {
            listOf(copy(west = start, east = end))
        } else {
            listOf(copy(west = start, east = 180.0), copy(west = -180.0, east = end - 360.0))
        }
    }

    val showClusters: Boolean get() = zoom < 12
}
