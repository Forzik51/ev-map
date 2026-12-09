package com.evmap.serverapp.features.search.api.dto

/**
 * Reprezentuje zestaw wyników uporządkowanych według rodzaju w kontrakcie API.
 *
 * @property limit maksymalna liczba zwracanych elementów.
 */
data class ViewSearchResponse(
    val type: String,
    val limit: Int,
    val events: List<ViewSearchEvent> = emptyList(),
    val users: List<ViewSearchUser> = emptyList(),
    val locations: List<ViewSearchLocation> = emptyList(),
    val categories: List<ViewSearchCategory> = emptyList(),
)
