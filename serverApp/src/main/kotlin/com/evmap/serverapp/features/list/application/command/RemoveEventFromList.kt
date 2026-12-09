package com.evmap.serverapp.features.list.application.command

import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa zapisane powiązanie wydarzenia z listą. */
@Service
class RemoveEventFromList(
    private val repo: ListRepositoryPort,
) {
    /**
     * Usuwa zapisane powiązanie wydarzenia z listą.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    fun handle(listId: Long, eventId: Long) {
        repo.removeEvent(listId, eventId)
    }
}
