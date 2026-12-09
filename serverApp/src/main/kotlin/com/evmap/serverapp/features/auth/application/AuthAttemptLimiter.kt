package com.evmap.serverapp.features.auth.application

import com.evmap.serverapp.config.AuthRateLimitProperties
import org.jooq.DSLContext
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.support.TransactionTemplate
import java.security.MessageDigest
import java.time.Clock
import java.time.OffsetDateTime
import java.time.ZoneOffset

/**
 * Sygnalizuje wyczerpanie limitu i przechowuje liczbę sekund do kolejnego okna.
 *
 * @property retryAfterSeconds minimalny czas oczekiwania na następne żądanie w sekundach.
 */
class AuthRateLimited(val retryAfterSeconds: Long) : RuntimeException("Too many attempts. Try again later.")

/**
 * Egzekwuje stałe okna prób w PostgreSQL. Liczniki są zapisywane atomowo i niezależnie od transakcji sprawdzającej
 * dane logowania.
 *
 * @property clock źródło czasu używane do ustalenia ważności i granic okien.
 */
@Service
class AuthAttemptLimiter(
    private val db: DSLContext,
    private val clock: Clock,
    private val settings: AuthRateLimitProperties,
    manager: PlatformTransactionManager,
) {
    private val independent = TransactionTemplate(manager).apply {
        propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRES_NEW
    }

    /**
     * Rejestruje próbę logowania w oknie przypisanym do adresu IP klienta.
     *
     * @param ip adres IP klienta.
     * @throws AuthRateLimited gdy licznik przekracza limit bieżącego okna.
     */
    fun loginIp(ip: String) = check("login-ip", ip, settings.loginIpLimit, settings.loginWindowSeconds)
    /**
     * Rejestruje próbę rejestracji w oknie IP współdzielonym przez obie trasy tworzenia konta.
     *
     * @param ip adres IP klienta.
     * @throws AuthRateLimited gdy licznik przekracza limit bieżącego okna.
     */
    fun registrationIp(ip: String) = check("register-ip", ip, settings.registrationIpLimit, settings.registrationWindowSeconds)
    /**
     * Rejestruje próbę logowania dla klucza konta niezależnego od użytego wariantu identyfikatora.
     *
     * @param key kanoniczny klucz konta albo znormalizowane oznaczenie nieznanego użytkownika.
     * @throws AuthRateLimited gdy licznik przekracza limit bieżącego okna.
     */
    fun loginAccount(key: String) = check("login-account", key, settings.loginAccountLimit, settings.loginWindowSeconds)

    /**
     * Haszuje klucz ograniczenia i atomowo zwiększa licznik bieżącego okna w niezależnej transakcji.
     *
     * @param scope rodzaj naliczanej operacji.
     * @param key identyfikator grupy prób przed haszowaniem.
     * @param limit liczba prób dozwolonych w jednym oknie.
     * @param window długość okna w sekundach.
     * @throws AuthRateLimited gdy wartość licznika przekracza dozwolony limit.
     */
    private fun check(scope: String, key: String, limit: Int, window: Long) {
        val now = clock.instant().epochSecond
        val start = Math.floorDiv(now, window) * window
        val end = start + window
        val hash = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        // Commit independently: a rejected password must not roll back its attempt counter.
        val count = independent.execute {
            db.fetchOne("""
                INSERT INTO auth_rate_limit(scope, key_hash, window_start, attempts, expires_at)
                VALUES (?, ?, ?, 1, CAST(? AS timestamptz))
                ON CONFLICT (scope, key_hash, window_start) DO UPDATE
                SET attempts = LEAST(auth_rate_limit.attempts + 1, ?)
                RETURNING attempts
            """.trimIndent(), scope, hash, start, OffsetDateTime.ofInstant(java.time.Instant.ofEpochSecond(end), ZoneOffset.UTC), limit + 1)
                ?.get(0, Int::class.java)!!
        }!!
        if (count > limit) throw AuthRateLimited((end - now).coerceAtLeast(1))
    }

    /** Usuwa liczniki, których okna czasowe już wygasły. */
    @Scheduled(fixedDelayString = "\${app.security.auth-limits.cleanup-ms:3600000}")
    fun cleanup() {
        db.execute("DELETE FROM auth_rate_limit WHERE expires_at <= CAST(? AS timestamptz)", OffsetDateTime.now(clock))
    }
}
