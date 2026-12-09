package com.evmap.serverapp.features.event.application.query

import com.evmap.serverapp.features.event.api.dto.ViewEvent
import com.evmap.serverapp.features.event.infra.read.EventReadRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera stronę spersonalizowanego strumienia wydarzeń. */
@Service
class GetPersonalizedEvents(
    private val readRepo: EventReadRepository,
) {
    /**
     * Pobiera stronę spersonalizowanego strumienia wydarzeń.
     *
     * @param userId identyfikator konta użytkownika.
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     * @param pageable parametry strony i kolejności wyników.
     */
    fun handle(userId: Long, lat: Double?, lng: Double?, pageable: Pageable): Page<ViewEvent> =
        readRepo.findPersonalizedViews(userId, lat, lng, pageable)
}
