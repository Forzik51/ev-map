package com.evmap.serverapp.features.auth.api.dto

import com.evmap.serverapp.shared.security.ValidPassword
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.util.UUID

/**
 * Adres e-mail, dla którego klient żąda rozpoczęcia odzyskiwania hasła.
 *
 * @property email adres poczty elektronicznej konta.
 */
data class ForgotPasswordRequest(
    @field:NotBlank @field:Email @field:Size(max = 254) val email: String,
)

/**
 * Potwierdzenie przyjęcia żądania, zawierające jego identyfikator i czas do ponowienia.
 *
 * @property requestId identyfikator żądania weryfikacji.
 * @property resendAfterSeconds czas do ponownego wysłania kodu w sekundach.
 */
data class ForgotPasswordResponse(
    val requestId: UUID,
    val resendAfterSeconds: Long,
    val message: String = "If an account exists for this email, a recovery code will be sent.",
)

/**
 * Identyfikator żądania odzyskiwania i kod podany do weryfikacji.
 *
 * @property requestId identyfikator żądania weryfikacji.
 * @property code kod weryfikacyjny przekazany przez użytkownika.
 */
data class VerifyPasswordCodeRequest(
    val requestId: UUID,
    @field:Pattern(regexp = "[0-9]{8}") val code: String,
)

/**
 * Jednorazowy token i czas ważności uprawnienia wydanego po weryfikacji kodu.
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
data class ResetPasswordRequest(
    @field:Pattern(regexp = "[A-Za-z0-9_-]{43}") val resetToken: String,
    @field:ValidPassword val newPassword: String,
)
