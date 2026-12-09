package com.evmap.mobileapp.core.data.dto

/**
 * Dane wydarzenia odczytywane z API, w tym harmonogram, statystyki i stan bieżącego użytkownika.
 *
 * @property userId identyfikator konta użytkownika.
 * @property locationId identyfikator miejsca, jeśli podano.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 * @property tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
 */
data class EventDto(
    val id: Long,
    val name: String,
    val description: String,
    val startsAt: String?,
    val endsAt: String? = null,
    val locationName: String? = null,
    val imagePath: String? = null,
    val userId: Long,
    val repostsCount: Int = 0,
    val ratingsCount: Int = 0,
    val commentsCount: Int = 0,
    val categories: List<EventCategoryDto> = emptyList(),
    val locationId: Long? = null,
    val ratingAvg: Double? = null,
    val myRating: Double? = null,
    val myShared: Boolean = false,
    val createdAt: String? = null,
    val dateMode: String = "DATETIME",
    val startsOn: String? = null,
    val endsOn: String? = null,
    val timeZone: String = "UTC",
    val tags: List<String> = emptyList(),
)

/**
 * Treść żądania zapisu wydarzenia z lokalizacją, harmonogramem i klasyfikacją.
 *
 * @property locationId identyfikator miejsca.
 * @property categoryIds identyfikatory kategorii używane do filtrowania.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 * @property tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
 * @property clientRequestId identyfikator żądania umożliwiający rozpoznanie ponowienia.
 */
data class CreateEventRequest(
    val name: String,
    val description: String,
    val startsAt: String?,
    val endsAt: String? = null,
    val locationId: Long,
    val categoryIds: List<Long>,
    val dateMode: String = if(startsAt == null) "UNSPECIFIED" else "DATETIME",
    val startsOn: String? = null,
    val endsOn: String? = null,
    val timeZone: String = "UTC",
    val tags: List<String> = emptyList(),
    val clientRequestId: String? = null,
)

/** Reprezentuje kategorię przypisaną do wydarzenia w kontrakcie API. */
data class EventCategoryDto(
    val id: Long,
    val name: String,
)

/**
 * Reprezentuje komentarz wydarzenia i jego autora w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class EventCommentDto(
    val id: Long,
    val text: String,
    val eventId: Long,
    val parentCommentId: Long?,
    val commentAt: String,
    val userId: Long,
    val username: String?,
)

/**
 * Reprezentuje ocenę wydarzenia i jej autora w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class EventReactionDto(
    val eventId: Long,
    val userId: Long,
    val username: String?,
    val rating: Double,
)

/**
 * Reprezentuje zdjęcie wydarzenia wraz z położeniem w galerii w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 */
data class EventPhotoDto(
    val id: Long,
    val eventId: Long,
    val imagePath: String,
)
