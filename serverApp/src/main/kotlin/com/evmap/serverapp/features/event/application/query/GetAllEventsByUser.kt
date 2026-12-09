package com.evmap.serverapp.features.event.application.query

import com.evmap.serverapp.features.event.api.dto.ViewEvent
import com.evmap.serverapp.features.event.infra.read.EventReadRepository
import org.springframework.stereotype.Service
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

/** Przypadek użycia warstwy aplikacji. Pobiera stronę wydarzeń wskazanego autora. */
@Service
class GetAllEventsByUser(
    private val readRepo: EventReadRepository
) {
    /**
     * Pobiera stronę wydarzeń wskazanego autora.
     *
     * @param pageable parametry strony i kolejności wyników.
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(pageable: Pageable, userId: Long? = null): Page<ViewEvent> =
        readRepo.findAllViews(pageable, userId)
}
