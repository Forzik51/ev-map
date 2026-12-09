package com.evmap.serverapp.features.user.application.command

import com.evmap.serverapp.features.user.domian.UserRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Tworzy relację obserwowania innego konta. */
@Service
class FollowUser(
    private val repo: UserRepositoryPort,
) {
    /**
     * Tworzy relację obserwowania innego konta.
     *
     * @param userId identyfikator konta użytkownika.
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    fun handle(userId: Long, targetUserId: Long) {
        repo.follow(userId, targetUserId)
    }
}
