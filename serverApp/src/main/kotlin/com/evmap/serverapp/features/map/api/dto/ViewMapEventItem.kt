package com.evmap.serverapp.features.map.api.dto

/**
 * Reprezentuje zdarzenie przestrzenne z lokalizacją, geometrią i oceną w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property regionGeoJson geometria obszaru lub trasy zapisana jako GeoJSON.
 * @property distanceMeters odległość od punktu zapytania w metrach.
 */
data class ViewMapEventItem(
    val eventId: Long,
    val eventName: String,
    val locationName: String?,
    val geometryType: String,
    val point: ViewMapPoint,
    val regionGeoJson: String?,
    val distanceMeters: Double?,
    val ratingAvg: Double,
    val ratingsCount: Int,
    val categories: List<ViewMapCategory>,
)
