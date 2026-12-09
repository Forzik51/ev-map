package com.evmap.mobileapp.core.data.dto

/** Nazwa przekazywana przy tworzeniu prywatnej listy. */
data class CreateListRequest(
    val name: String,
)

/**
 * Podsumowanie zapisanej listy z identyfikatorem, nazwą, właścicielem i liczbą wydarzeń.
 *
 * @property userId identyfikator konta użytkownika.
 */
data class ListDto(
    val id: Long,
    val name: String,
    val userId: Long,
    val eventsCount: Int,
)

/** Reprezentuje szczegóły prywatnej listy i jej zawartość w kontrakcie API. */
data class SavedListDetailsDto(val list: ListDto, val events: List<EventDto>)
