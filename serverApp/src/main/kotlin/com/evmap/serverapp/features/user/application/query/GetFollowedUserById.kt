package com.evmap.serverapp.features.user.application.query

import com.evmap.serverapp.features.user.api.dto.ViewUserShort
import com.evmap.serverapp.features.user.infra.read.UserReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera profile użytkowników obserwujących wskazane konto. */
@Service
class GetFollowedUserById(
    private val readRepo: UserReadRepository,
) {
    /**
     * Pobiera profile użytkowników obserwujących wskazane konto.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long): List<ViewUserShort> = readRepo.findFollowers(userId)
}
