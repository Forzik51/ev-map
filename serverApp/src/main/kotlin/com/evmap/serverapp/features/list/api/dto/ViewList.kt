package com.evmap.serverapp.features.list.api.dto

/**
 * Reprezentuje prywatną listę wydarzeń w kontrakcie API.
 *
 * @property userId identyfikator konta użytkownika.
 */
data class ViewList(
    val id: Long,
    val name: String,
    val userId: Long,
    val eventsCount: Int,
)
