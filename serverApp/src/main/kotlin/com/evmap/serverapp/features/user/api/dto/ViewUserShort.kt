package com.evmap.serverapp.features.user.api.dto

/**
 * Reprezentuje skrócony profil używany na listach osób w kontrakcie API.
 *
 * @property username nazwa użytkownika.
 */
data class ViewUserShort(
    val id: Long,
    val username: String,
    val pageDescription: String,
    val path: String? = null,
)
