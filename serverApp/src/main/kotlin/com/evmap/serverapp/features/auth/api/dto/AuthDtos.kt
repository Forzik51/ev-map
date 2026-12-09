package com.evmap.serverapp.features.auth.api.dto

import com.evmap.serverapp.features.user.api.dto.CreateUser
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank

/**
 * Dane logowania z nazwą użytkownika lub adresem e-mail oraz hasłem.
 *
 * @property usernameOrEmail nazwa użytkownika lub adres e-mail.
 * @property password hasło przekazywane w celu weryfikacji danych konta.
 */
data class LoginRequest(
    @field:NotBlank
    val usernameOrEmail: String,

    @field:NotBlank
    val password: String,
)

/**
 * Token odświeżania przekazywany przy odnowieniu lub zamknięciu sesji.
 *
 * @property refreshToken token służący do odnowienia lub unieważnienia sesji.
 */
data class RefreshTokenRequest(
    @field:NotBlank
    val refreshToken: String,
)

/** Dane rejestracyjne używane do utworzenia konta i rozpoczęcia sesji. */
data class RegisterRequest(
    @field:Valid
    val user: CreateUser,
)

/**
 * Odpowiedź uwierzytelniania zawierająca tokeny, czas ważności i dane identyfikacyjne konta.
 *
 * @property refreshToken token służący do odnowienia lub unieważnienia sesji.
 * @property expiresInSeconds czas ważności wyrażony w sekundach.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val userId: Long,
    val username: String,
)
