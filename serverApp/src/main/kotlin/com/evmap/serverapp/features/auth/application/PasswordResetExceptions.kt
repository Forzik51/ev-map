package com.evmap.serverapp.features.auth.application

/** Sygnalizuje odrzucenie kodu odzyskiwania hasła. */
class InvalidPasswordResetCode : RuntimeException("The code is invalid or has expired. Request a new code.")
/** Sygnalizuje odrzucenie uprawnienia do ustawienia nowego hasła. */
class InvalidPasswordResetToken : RuntimeException("Your password reset session has expired. Start again.")
/**
 * Sygnalizuje osiągnięcie limitu odzyskiwania hasła i określa czas ponowienia.
 *
 * @property retryAfterSeconds minimalny czas oczekiwania na następne żądanie w sekundach.
 */
class PasswordResetRateLimited(val retryAfterSeconds: Long) : RuntimeException("Too many requests. Please try again later.")
/**
 * Zdarzenie po zmianie hasła, pozwalające odłączyć sesje z nieaktualnymi uprawnieniami.
 *
 * @property userId identyfikator konta użytkownika.
 */
data class PasswordChangedEvent(val userId: Long)
