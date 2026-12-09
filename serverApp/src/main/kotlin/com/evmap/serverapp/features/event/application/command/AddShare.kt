package com.evmap.serverapp.features.event.application.command

import com.evmap.serverapp.features.event.domain.EventRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Rejestruje udostępnienie wydarzenia przez użytkownika. */
@Service
class AddShare(
    private val repo: EventRepositoryPort,
) {
    /**
     * Rejestruje udostępnienie wydarzenia przez użytkownika.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(eventId: Long, userId: Long) {
        repo.addShare(eventId, userId)
    }
}
