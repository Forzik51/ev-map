package com.evmap.serverapp.features.event.api.dto

/**
 * Reprezentuje wydarzenie z harmonogramem i danymi organizatora w kontrakcie API.
 *
 * @property userId identyfikator konta użytkownika.
 * @property locationId identyfikator miejsca.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 * @property tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
 */
data class ViewEvent(
    val id: Long,
    val name: String,
    val description: String,
    val startsAt: String?,
    val endsAt: String?,
    val locationName: String?,
    val imagePath: String?,
    val userId: Long,
    val repostsCount: Int,
    val ratingsCount: Int,
    val commentsCount: Int,
    val categories: List<ViewEventCategory> = emptyList(),
    val locationId: Long,
    val ratingAvg: Double?,
    val myRating: Double? = null,
    val myShared: Boolean = false,
    val createdAt: String? = null,
    val dateMode: String = "DATETIME",
    val startsOn: String? = null,
    val endsOn: String? = null,
    val timeZone: String = "UTC",
    val tags: List<String> = emptyList(),
)
