package com.evmap.serverapp.features.user.api.dto

import java.time.LocalDate

/**
 * Odpowiedź z publicznymi polami profilu bez danych kontaktowych i daty urodzenia.
 *
 * @property username nazwa użytkownika.
 */
data class ViewPublicUser(
    val id: Long,
    val name: String,
    val surname: String?,
    val username: String,
    val pageDescription: String,
    val path: String?,
    val followersCount: Int,
    val followingCount: Int,
)

/**
 * Pełna reprezentacja własnego profilu wraz z edytowalnymi polami kontaktowymi.
 *
 * @property email adres poczty elektronicznej konta.
 * @property username nazwa użytkownika.
 */
data class ViewUser(
    val id: Long,
    val name: String,
    val surname: String?,
    val email: String,
    val phone: String?,
    val birthdate: LocalDate?,
    val username: String,
    val pageDescription: String,
    val path: String?,
    val followersCount: Int,
    val followingCount: Int,
)
