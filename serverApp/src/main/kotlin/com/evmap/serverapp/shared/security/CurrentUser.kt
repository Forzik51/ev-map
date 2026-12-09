package com.evmap.serverapp.shared.security

import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component
import org.springframework.web.server.ResponseStatusException

/**
 * Tożsamość bieżącego użytkownika API, obejmująca identyfikator i uprawnienia.
 *
 * @property username nazwa użytkownika.
 */
data class CurrentUser(
    val id: Long,
    val username: String?,
    val role: String = "USER",
) {
    val isAdmin: Boolean
        get() = role == "ADMIN"
}

/** Odczytuje tożsamość z kontekstu zabezpieczeń i sprawdza uprawnienia właściciela lub administratora. */
@Component
class CurrentUserProvider {
    /** Odczytuje tożsamość bieżącego użytkownika z kontekstu zabezpieczeń. */
    fun get(): CurrentUser {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalStateException("Authentication is missing")
        return fromAuthentication(authentication)
    }

    /** Tworzy tożsamość bieżącego użytkownika z danych uwierzytelnienia. */
    fun fromAuthentication(authentication: Authentication): CurrentUser {
        val principal = authentication.principal
        if (principal is Jwt) {
            val id = principal.subject.toLong()
            return CurrentUser(
                id = id,
                username = principal.getClaimAsString("username"),
                role = principal.getClaimAsString("role") ?: "USER",
            )
        }
        return CurrentUser(id = authentication.name.toLong(), username = null)
    }

    /**
     * Zezwala na działanie we własnym koncie albo z uprawnieniami administratora.
     *
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     * @throws ResponseStatusException gdy operacja dotyczy innego konta i użytkownik nie ma roli administratora.
     */
    fun requireSelfOrAdmin(targetUserId: Long) {
        val currentUser = get()
        if (currentUser.id != targetUserId && !currentUser.isAdmin) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied")
        }
    }

    /** Sprawdza, czy bieżąca tożsamość ma rolę administratora. */
    fun requireAdmin() {
        if (!get().isAdmin) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required")
        }
    }
}
