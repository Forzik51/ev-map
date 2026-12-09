package com.evmap.serverapp.features.user.application.command

import com.evmap.serverapp.features.user.domian.UserRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa relację obserwowania innego konta. */
@Service
class UnfollowUser(
    private val repo: UserRepositoryPort,
) {
    /**
     * Usuwa relację obserwowania innego konta.
     *
     * @param userId identyfikator konta użytkownika.
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    fun handle(userId: Long, targetUserId: Long) {
        repo.unfollow(userId, targetUserId)
    }
}
