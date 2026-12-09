package com.evmap.serverapp.features.event.application.query

import com.evmap.serverapp.features.event.api.dto.ViewEvent
import com.evmap.serverapp.features.event.infra.read.EventReadRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera chronologiczną listę wydarzeń z paginacją. */
@Service
class GetEventsLine(
    private val readRepo: EventReadRepository,
) {
    /**
     * Pobiera chronologiczną listę wydarzeń z paginacją.
     *
     * @param pageable parametry strony i kolejności wyników.
     */
    fun handle(pageable: Pageable): Page<ViewEvent> = readRepo.findAllViews(pageable)
}
