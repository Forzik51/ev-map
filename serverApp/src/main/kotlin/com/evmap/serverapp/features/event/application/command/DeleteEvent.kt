package com.evmap.serverapp.features.event.application.command

import com.evmap.serverapp.features.event.domain.EventRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa wydarzenie i koordynuje sprzątanie jego zdjęć. */
@Service
class DeleteEvent(
    private val repo: EventRepositoryPort,
) {
    /**
     * Usuwa wydarzenie i koordynuje sprzątanie jego zdjęć.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun handle(eventId: Long) {
        repo.delete(eventId)
    }
}
