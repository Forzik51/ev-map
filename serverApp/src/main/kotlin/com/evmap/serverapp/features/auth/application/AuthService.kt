package com.evmap.serverapp.features.auth.application

import com.evmap.serverapp.features.auth.api.dto.AuthResponse
import com.evmap.serverapp.features.auth.api.dto.LoginRequest
import com.evmap.serverapp.features.auth.api.dto.RefreshTokenRequest
import com.evmap.serverapp.features.auth.api.dto.RegisterRequest
import com.evmap.serverapp.features.auth.infra.AuthRepository
import com.evmap.serverapp.features.auth.infra.AuthUser
import com.evmap.serverapp.features.user.application.command.CreateUser
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneOffset

/** Rejestruje konta, uwierzytelnia dane logowania oraz wydaje, rotuje i unieważnia tokeny sesji. */
@Service
class AuthService(
    private val authRepository: AuthRepository,
    private val createUser: CreateUser,
    private val jwtTokenService: JwtTokenService,
    private val passwordEncoder: PasswordEncoder,
    private val attemptLimiter: AuthAttemptLimiter,
    private val transactions: TransactionTemplate,
    @Value("\${app.security.jwt.refresh-token-days:30}") refreshTokenDays: Long,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val refreshTokenTtl: Duration = Duration.ofDays(refreshTokenDays)

    /** Tworzy konto i wydaje pierwszą parę tokenów sesji. */
    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        val userId = createUser.handle(request.user)
        val user = authRepository.findUserById(userId) ?: throw InvalidCredentialsException()
        log.info("Registered userId={}", userId)
        return issueTokens(user)
    }

    /**
     * Rozpoznaje konto, nalicza próbę i w osobnej transakcji sprawdza aktualny skrót hasła pod blokadą wiersza.
     *
     * @return tokeny i dane użytkownika po poprawnym uwierzytelnieniu.
     * @throws InvalidCredentialsException gdy konto nie istnieje lub hasło nie pasuje.
     */
    fun login(request: LoginRequest): AuthResponse {
        val candidate = authRepository.findUserByUsernameOrEmail(request.usernameOrEmail.trim())
        attemptLimiter.loginAccount(candidate?.let { "user:${it.id}" }
            ?: "unknown:${request.usernameOrEmail.trim().lowercase(java.util.Locale.ROOT)}")
        if (candidate == null) throw InvalidCredentialsException()
        // Rate limits commit before the credential transaction acquires a connection/row lock.
        return transactions.execute {
            val user = authRepository.findUserByIdForUpdate(candidate.id) ?: throw InvalidCredentialsException()
            if (!passwordEncoder.matches(request.password, user.passwordHash)) {
                log.warn("Failed login for userId={}", user.id)
                throw InvalidCredentialsException()
            }
            log.info("Successful login for userId={}", user.id)
            issueTokens(user)
        }!!
    }

    /** Sprawdza token odświeżania, odwołuje jego dotychczasowe użycie i wydaje nową parę tokenów. */
    @Transactional
    fun refresh(request: RefreshTokenRequest): AuthResponse {
        val candidate = authRepository.findRefreshToken(request.refreshToken)
            ?: throw InvalidRefreshTokenException()
        val user = authRepository.findUserByIdForUpdate(candidate.userId) ?: throw InvalidRefreshTokenException()
        val stored = authRepository.findRefreshToken(request.refreshToken) ?: throw InvalidRefreshTokenException()
        if (stored.revokedAt != null || stored.expiresAt.isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw InvalidRefreshTokenException()
        }

        authRepository.revokeRefreshToken(request.refreshToken)
        log.info("Refreshed token for userId={}", user.id)
        return issueTokens(user)
    }

    /** Odwołuje przekazany token odświeżania, jeżeli istnieje w magazynie. */
    fun logout(request: RefreshTokenRequest) {
        authRepository.revokeRefreshToken(request.refreshToken)
    }

    /** Tworzy odpowiedź sesji z tokenem dostępu i nowym tokenem odświeżania. */
    private fun issueTokens(user: AuthUser): AuthResponse {
        val refreshToken = authRepository.createRefreshToken(
            userId = user.id,
            expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plus(refreshTokenTtl),
        )
        return AuthResponse(
            accessToken = jwtTokenService.createAccessToken(user),
            refreshToken = refreshToken,
            expiresInSeconds = jwtTokenService.accessTokenTtl.seconds,
            userId = user.id,
            username = user.username,
        )
    }
}
