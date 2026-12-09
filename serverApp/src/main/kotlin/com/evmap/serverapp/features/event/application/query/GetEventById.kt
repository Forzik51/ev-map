package com.evmap.serverapp.features.event.application.query

import com.evmap.serverapp.features.event.api.dto.ViewEvent
import com.evmap.serverapp.features.event.infra.read.EventReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera szczegóły wskazanego wydarzenia. */
@Service
class GetEventById(private val readRepo: EventReadRepository) {
    /** Pobiera szczegóły wskazanego wydarzenia. */
    fun handle(id: Long): ViewEvent = readRepo.findViewById(id)

    /**
     * Uzupełnia widok wydarzenia o ocenę i stan udostępnienia bieżącego odbiorcy.
     *
     * @param viewerId identyfikator użytkownika oglądającego zasób.
     */
    fun handleForViewer(id: Long, viewerId: Long): ViewEvent =
        handle(id).copy(myRating = readRepo.findUserRating(id, viewerId), myShared = readRepo.isSharedBy(id, viewerId))
}
