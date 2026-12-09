package com.evmap.mobileapp.core.data.dto

/**
 * Publiczna reprezentacja profilu bez adresu e-mail, telefonu i daty urodzenia.
 *
 * @property username nazwa użytkownika.
 */
data class PublicUserDto(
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
 * Pełne dane własnego profilu, wykorzystywane także do edycji danych kontaktowych.
 *
 * @property email adres poczty elektronicznej konta.
 * @property username nazwa użytkownika.
 */
data class UserDto(
    val id: Long,
    val name: String,
    val surname: String?,
    val email: String,
    val phone: String?,
    val birthdate: String?,
    val username: String,
    val pageDescription: String,
    val path: String?,
    val followersCount: Int,
    val followingCount: Int,
)

/**
 * Reprezentuje skrócony profil używany na listach osób w kontrakcie API.
 *
 * @property username nazwa użytkownika.
 */
data class UserShortDto(
    val id: Long,
    val username: String,
    val pageDescription: String,
    val path: String? = null,
)

/**
 * Pola profilu przesyłane podczas aktualizacji własnego konta.
 *
 * @property username nazwa użytkownika.
 */
data class UpdateProfileRequest(
    val name: String = "",
    val surname: String? = null,
    val username: String = "",
    val phone: String = "",
    val pageDescription: String = "",
    val dateOfBirth: String? = null,
    val updateDateOfBirth: Boolean = true,
)

/**
 * Reprezentuje zdjęcie profilowe i jego ścieżkę w kontrakcie API.
 *
 * @property userId identyfikator konta użytkownika.
 */
data class UserPhotoDto(
    val userId: Long,
    val path: String,
)
