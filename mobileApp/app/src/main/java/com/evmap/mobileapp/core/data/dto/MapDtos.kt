package com.evmap.mobileapp.core.data.dto

/**
 * Punkt API mapy określony szerokością i długością geograficzną.
 *
 * @property lat szerokość geograficzna w stopniach.
 * @property lng długość geograficzna w stopniach.
 */
data class MapPointDto(
    val lat: Double,
    val lng: Double,
)

/** Reprezentuje kategorię wydarzenia używaną w zapytaniach mapy w kontrakcie API. */
data class MapCategoryDto(
    val id: Long,
    val name: String,
)

/**
 * Reprezentuje zdarzenie przestrzenne z lokalizacją, geometrią i oceną w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property regionGeoJson geometria obszaru lub trasy zapisana jako GeoJSON.
 * @property distanceMeters odległość od punktu zapytania w metrach.
 */
data class MapEventItemDto(
    val eventId: Long,
    val eventName: String,
    val locationName: String?,
    val geometryType: String,
    val point: MapPointDto,
    val regionGeoJson: String?,
    val distanceMeters: Double?,
    val ratingAvg: Double,
    val ratingsCount: Int,
    val categories: List<MapCategoryDto>,
)

/** Reprezentuje skupisko wydarzeń i liczbę jego elementów w kontrakcie API. */
data class MapClusterDto(
    val count: Int,
    val point: MapPointDto,
)

/**
 * Reprezentuje szczegóły wydarzenia oczekiwane przy podglądzie na mapie w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property regionGeoJson geometria obszaru lub trasy zapisana jako GeoJSON.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 */
data class MapEventDetailsDto(
    val eventId: Long,
    val eventName: String,
    val description: String,
    val startsAt: String?,
    val endsAt: String?,
    val locationName: String?,
    val geometryType: String,
    val point: MapPointDto,
    val regionGeoJson: String?,
    val imagePath: String?,
    val ratingAvg: Double,
    val ratingsCount: Int,
    val repostsCount: Int,
    val commentsCount: Int,
    val categories: List<MapCategoryDto>,
    val dateMode: String = "DATETIME",
    val startsOn: String? = null,
    val endsOn: String? = null,
    val timeZone: String = "UTC",
)
