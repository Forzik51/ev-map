package com.evmap.serverapp.features.list.application.query

import com.evmap.serverapp.features.list.infra.read.ListReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera wydarzenia przypisane do zapisanej listy. */
@Service
class GetEventsFromList(
    private val readRepo: ListReadRepository,
) {
    /**
     * Pobiera wydarzenia przypisane do zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun handle(listId: Long): List<Long> = readRepo.findEventIds(listId)
}
