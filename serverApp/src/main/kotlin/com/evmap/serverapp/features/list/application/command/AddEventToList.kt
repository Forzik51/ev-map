package com.evmap.serverapp.features.list.application.command

import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Dodaje wydarzenie do zapisanej listy. */
@Service
class AddEventToList(
    private val repo: ListRepositoryPort,
) {
    /**
     * Dodaje wydarzenie do zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    fun handle(listId: Long, eventId: Long) {
        repo.addEvent(listId, eventId)
    }
}
