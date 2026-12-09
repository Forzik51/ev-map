package com.evmap.serverapp.features.event.application.command

import com.evmap.serverapp.features.event.domain.EventRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Dodaje lub aktualizuje ocenę wydarzenia. */
@Service
class AddReaction(
    private val repo: EventRepositoryPort,
) {
    /**
     * Dodaje lub aktualizuje ocenę wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(eventId: Long, userId: Long, reaction: String) {
        repo.addReaction(eventId, userId, reaction)
    }
}
