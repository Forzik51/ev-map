package com.evmap.serverapp.features.search.api.dto

/**
 * Reprezentuje skrócony profil zwrócony przez wyszukiwanie w kontrakcie API.
 *
 * @property username nazwa użytkownika.
 */
data class ViewSearchUser(
    val id: Long,
    val username: String,
    val name: String,
    val surname: String?,
    val pageDescription: String,
)
