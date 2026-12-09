package com.evmap.serverapp.features.search.api.dto

/**
 * Reprezentuje wydarzenie zwrócone w wynikach wyszukiwania w kontrakcie API.
 *
 * @property distanceMeters odległość od punktu zapytania w metrach.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 */
data class ViewSearchEvent(
    val id: Long,
    val name: String,
    val description: String,
    val locationName: String?,
    val startsAt: String?,
    val ratingAvg: Double,
    val ratingsCount: Int,
    val distanceMeters: Double?,
    val categories: List<ViewSearchCategory>,
    val matchedFields: List<String> = emptyList(),
    val dateMode: String = "DATETIME",
    val startsOn: String? = null,
    val endsOn: String? = null,
    val timeZone: String = "UTC",
)
