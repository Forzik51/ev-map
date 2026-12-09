package com.evmap.serverapp.features.user.application.query

import com.evmap.serverapp.features.user.api.dto.ViewUserShort
import com.evmap.serverapp.features.user.infra.read.UserReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera profile kont obserwowanych przez wskazanego użytkownika. */
@Service
class GetFollowingUserById(
    private val readRepo: UserReadRepository,
) {
    /**
     * Pobiera profile kont obserwowanych przez wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long): List<ViewUserShort> = readRepo.findFollowing(userId)
}
