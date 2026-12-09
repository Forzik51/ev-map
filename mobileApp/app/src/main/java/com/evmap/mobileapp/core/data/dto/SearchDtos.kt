package com.evmap.mobileapp.core.data.dto

/** Reprezentuje kategorię zwróconą przez wyszukiwanie w kontrakcie API. */
data class SearchCategoryDto(
    val id: Long,
    val name: String,
)

/**
 * Reprezentuje wydarzenie zwrócone w wynikach wyszukiwania w kontrakcie API.
 *
 * @property distanceMeters odległość od punktu zapytania w metrach.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 */
data class SearchEventDto(
    val id: Long,
    val name: String,
    val description: String,
    val locationName: String?,
    val startsAt: String?,
    val ratingAvg: Double,
    val ratingsCount: Int,
    val distanceMeters: Double?,
    val categories: List<SearchCategoryDto>,
    val matchedFields: List<String> = emptyList(),
    val dateMode: String = "DATETIME",
    val startsOn: String? = null,
    val endsOn: String? = null,
    val timeZone: String = "UTC",
)

/**
 * Reprezentuje skrócony profil zwrócony przez wyszukiwanie w kontrakcie API.
 *
 * @property username nazwa użytkownika.
 */
data class SearchUserDto(
    val id: Long,
    val username: String,
    val name: String,
    val surname: String?,
    val pageDescription: String,
)

/**
 * Reprezentuje lokalizację zwróconą w wynikach wyszukiwania w kontrakcie API.
 *
 * @property categoryId identyfikator wybranej kategorii.
 */
data class SearchLocationDto(
    val id: Long,
    val name: String,
    val categoryId: Long,
    val categoryName: String?,
)

/**
 * Zestaw wyników wyszukiwania podzielony na obsługiwane rodzaje.
 *
 * @property limit maksymalna liczba zwracanych elementów.
 */
data class SearchResponseDto(
    val type: String,
    val limit: Int,
    val events: List<SearchEventDto> = emptyList(),
    val users: List<SearchUserDto> = emptyList(),
    val locations: List<SearchLocationDto> = emptyList(),
    val categories: List<SearchCategoryDto> = emptyList(),
)

/** Reprezentuje podpowiedź używaną podczas wyszukiwania w kontrakcie API. */
data class SearchSuggestionDto(
    val type: String,
    val value: String,
    val label: String,
)
