package com.evmap.mobileapp.core.data.dto

/**
 * Adres e-mail przesyłany w celu rozpoczęcia odzyskiwania hasła.
 *
 * @property email adres poczty elektronicznej konta.
 */
data class ForgotPasswordRequest(val email: String)
/**
 * Odpowiedź przyjęcia żądania kodu z identyfikatorem i czasem do ponowienia.
 *
 * @property requestId identyfikator żądania weryfikacji.
 * @property resendAfterSeconds czas do ponownego wysłania kodu w sekundach.
 */
data class ForgotPasswordResponse(val requestId: String, val resendAfterSeconds: Long, val message: String)
/**
 * Identyfikator żądania i kod przesyłane do weryfikacji odzyskiwania.
 *
 * @property requestId identyfikator żądania weryfikacji.
 * @property code kod weryfikacyjny przekazany przez użytkownika.
 */
data class VerifyPasswordCodeRequest(val requestId: String, val code: String)
/**
 * Token zmiany hasła i czas ważności zwracane po weryfikacji kodu.
 *
 * @property resetToken jednorazowy token uprawniający do zmiany hasła.
 * @property expiresInSeconds czas ważności wyrażony w sekundach.
 */
data class VerifyPasswordCodeResponse(val resetToken: String, val expiresInSeconds: Long)
/**
 * Jednorazowy token i nowe hasło przesyłane do zakończenia odzyskiwania.
 *
 * @property resetToken jednorazowy token uprawniający do zmiany hasła.
 * @property newPassword nowe hasło ustawiane po potwierdzeniu odzyskiwania.
 */
data class ResetPasswordRequest(val resetToken: String, val newPassword: String)

/**
 * Dane logowania z nazwą użytkownika lub adresem e-mail oraz hasłem.
 *
 * @property usernameOrEmail nazwa użytkownika lub adres e-mail.
 * @property password hasło przekazywane w celu weryfikacji danych konta.
 */
data class LoginRequest(
    val usernameOrEmail: String,
    val password: String,
)

/**
 * Token odświeżania przekazywany przy odnowieniu lub zamknięciu sesji.
 *
 * @property refreshToken token służący do odnowienia lub unieważnienia sesji.
 */
data class RefreshTokenRequest(
    val refreshToken: String,
)

/** Dane rejestracyjne używane do utworzenia konta i rozpoczęcia sesji. */
data class RegisterRequest(
    val user: CreateUserRequest,
)

/**
 * Dane przesyłane podczas rejestracji konta z wymaganymi i opcjonalnymi polami profilu.
 *
 * @property email adres poczty elektronicznej konta.
 * @property username nazwa użytkownika.
 * @property password hasło konta przekazywane przy rejestracji.
 */
data class CreateUserRequest(
    val name: String,
    val surname: String?,
    val email: String,
    val phone: String?,
    val dateOfBirth: String?,
    val username: String,
    val pageDescription: String,
    val password: String,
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
