package com.evmap.serverapp.features.user.api.dto

/**
 * Reprezentuje zdjęcie profilowe i jego ścieżkę w kontrakcie API.
 *
 * @property userId identyfikator konta użytkownika.
 */
data class ViewUserPhoto(
    val userId: Long,
    val path: String,
)
